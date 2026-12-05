package org.iftm.modelo_api_rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ModeloApiRestApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void uc001LoginPorEmailEBloqueioAposTresTentativas() throws Exception {
        // Login válido usando o e-mail institucional (RNF01)
        login("carla@iftm.edu.br", "admin123");

        // UC001 RN03: após 3 tentativas incorretas consecutivas, bloqueia por 5 minutos
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"login": "helena@iftm.edu.br", "senha": "errada"}
                                    """))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login": "helena@iftm.edu.br", "senha": "aluno123"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail", containsString("bloqueado por 5 minutos")));
    }

    @Test
    void uc003Uc010FluxoCompletoEmprestimoRenovacaoPdfEDevolucao() throws Exception {
        String token = login("marcos@iftm.edu.br", "biblio123");

        Long leitorId = criarLeitor(token, "Mariana Teste", "701.802.903-11", "mariana.teste@aluno.iftm.edu.br");
        Long livroId = criarLivro(token, "Arquitetura Limpa", 2);

        MvcResult empRes = mvc.perform(post("/api/emprestimos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "livrosIds": [%d]}
                                """.formatted(leitorId, livroId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andReturn();

        JsonNode empJson = mapper.readTree(empRes.getResponse().getContentAsString());
        long empId = empJson.get("codigoEmprestimo").asLong();
        long itemId = empJson.get("itens").get(0).get("codigoItem").asLong();

        mvc.perform(get("/api/livros/" + livroId).header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.exemplaresDisponiveis").value(1));

        // UC010: emite comprovante em PDF
        mvc.perform(get("/api/emprestimos/" + empId + "/comprovante.pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        // Renova e devolve exemplar
        mvc.perform(post("/api/itens-emprestimo/" + itemId + "/renovacao")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.renovacoes").value(1));

        mvc.perform(post("/api/itens-emprestimo/" + itemId + "/devolucao")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEVOLVIDO"));

        mvc.perform(get("/api/livros/" + livroId).header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.exemplaresDisponiveis").value(2));
    }

    @Test
    void rnf02PortalDoAlunoPermiteConsultaEReservaMasBloqueiaRotasAdministrativas() throws Exception {
        String tokenAluno = login("andre@aluno.iftm.edu.br", "aluno123");

        // Aluno visualiza seu painel com notificações de prazo (RF11) e consulta catálogo (UC002)
        mvc.perform(get("/api/portal/painel").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emprestimosAtivos.length()", greaterThan(0)))
                .andExpect(jsonPath("$.notificacoesPrazo.length()", greaterThan(0)));

        mvc.perform(get("/api/livros").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk());

        // UC009: Aluno reserva o exemplar esgotado de Domain-Driven Design e recebe sua posição na fila
        MvcResult buscaDdd = mvc.perform(get("/api/livros").param("busca", "Domain-Driven")
                        .header("Authorization", "Bearer " + tokenAluno))
                .andReturn();
        long dddId = mapper.readTree(buscaDdd.getResponse().getContentAsString())
                .get("conteudo").get(0).get("codigo").asLong();

        mvc.perform(post("/api/portal/reservas")
                        .header("Authorization", "Bearer " + tokenAluno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"livroId": %d}
                                """.formatted(dddId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.posicaoFila").value(2));

        // RNF02: Aluno não pode acessar dashboard gerencial nem cadastrar livros
        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());
    }

    @Test
    void uc004Uc008PermissoesAdminERelatoriosPdfExcelSemUsuariosBloqueados() throws Exception {
        String tokenBiblio = login("marcos@iftm.edu.br", "biblio123");
        String tokenAdmin = login("carla@iftm.edu.br", "admin123");

        // UC008 RN01: bibliotecário não gera relatório gerencial; administrador gera PDF e Excel
        mvc.perform(get("/api/relatorios?tipo=USUARIOS").header("Authorization", "Bearer " + tokenBiblio))
                .andExpect(status().isForbidden());

        // UC008 RN03: Fernanda (bloqueada) não aparece no relatório de usuários
        mvc.perform(get("/api/relatorios?tipo=USUARIOS").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Fernanda Alves"))));

        mvc.perform(get("/api/relatorios/exportar.pdf?tipo=MOVIMENTACOES")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mvc.perform(get("/api/relatorios/exportar.xls?tipo=LIVROS")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());

        // UC004 RN01: apenas Admin altera regras
        String regraPayload = """
                {"prazoDias": 10, "multaPorDia": 1.50, "multaMax": 50.00,
                 "limiteEmprestimos": 4, "limiteRenovacoes": 2, "ativa": true}
                """;
        mvc.perform(put("/api/regras/1")
                        .header("Authorization", "Bearer " + tokenBiblio)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regraPayload))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/regras/1")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regraPayload))
                .andExpect(status().isOk());
    }

    @Test
    void uc005ImpedeEmprestimoDeBloqueadoEDuplicidadeDeBloqueio() throws Exception {
        String token = login("carla@iftm.edu.br", "admin123");
        Long livroId = criarLivro(token, "Engenharia de Software Moderna", 3);

        MvcResult busca = mvc.perform(get("/api/usuarios").param("busca", "Fernanda")
                        .header("Authorization", "Bearer " + token))
                .andReturn();
        long fernandaId = mapper.readTree(busca.getResponse().getContentAsString())
                .get("conteudo").get(0).get("codigoUsuario").asLong();

        // UC003 RN03 / UC005 RN02: bloqueada não pode pegar empréstimo
        mvc.perform(post("/api/emprestimos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "livrosIds": [%d]}
                                """.formatted(fernandaId, livroId)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("bloqueio")));

        // UC005 Fluxo Alternativo 4a: não permite bloquear usuário já bloqueado
        mvc.perform(post("/api/bloqueios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": %d, "motivo": "Novo bloqueio"}
                                """.formatted(fernandaId)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("já se encontra bloqueado")));
    }

    private String login(String loginOuEmail, String senha) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login": "%s", "senha": "%s"}
                                """.formatted(loginOuEmail, senha)))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private Long criarLeitor(String token, String nome, String cpf, String email) throws Exception {
        MvcResult res = mvc.perform(post("/api/usuarios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "%s", "cpf": "%s", "email": "%s", "tipoUsuario": "ALUNO"}
                                """.formatted(nome, cpf, email)))
                .andExpect(status().isCreated())
                .andReturn();
        return mapper.readTree(res.getResponse().getContentAsString()).get("codigoUsuario").asLong();
    }

    private Long criarLivro(String token, String titulo, int qtd) throws Exception {
        MvcResult res = mvc.perform(post("/api/livros")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "%s", "autor": "Autor Teste", "quantidadeExemplares": %d}
                                """.formatted(titulo, qtd)))
                .andExpect(status().isCreated())
                .andReturn();
        return mapper.readTree(res.getResponse().getContentAsString()).get("codigo").asLong();
    }
}
