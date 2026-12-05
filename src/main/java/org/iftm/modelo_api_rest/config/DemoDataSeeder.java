package org.iftm.modelo_api_rest.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.iftm.modelo_api_rest.entities.Bloqueio;
import org.iftm.modelo_api_rest.entities.Emprestimo;
import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.Reserva;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.EmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.LivroRepository;
import org.iftm.modelo_api_rest.repositories.ReservaRepository;
import org.iftm.modelo_api_rest.repositories.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popula o banco na primeira execução com contas de acesso e um cenário realista
 * (empréstimos em dia, atrasados, multas, reservas e bloqueio) usando datas relativas a hoje.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ReservaRepository reservaRepository;
    private final BloqueioRepository bloqueioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DemoDataSeeder(UsuarioRepository usuarioRepository,
                          LivroRepository livroRepository,
                          EmprestimoRepository emprestimoRepository,
                          ReservaRepository reservaRepository,
                          BloqueioRepository bloqueioRepository,
                          PasswordEncoder passwordEncoder,
                          Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.reservaRepository = reservaRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        LocalDate hoje = LocalDate.now(clock);
        LocalDateTime agora = LocalDateTime.now(clock);

        // Funcionários (contas de acesso ao sistema)
        funcionario("Carla Nogueira", "100.200.300-40", "carla@iftm.edu.br", TipoUsuario.ADMIN, "admin", "admin123");
        Usuario biblio = funcionario("Marcos Ribeiro", "200.300.400-50", "marcos@iftm.edu.br",
                TipoUsuario.BIBLIOTECARIO, "biblio", "biblio123");

        // Leitores
        Usuario andre = leitor("André Silva", "123.456.789-01", "20261001", "andre@aluno.iftm.edu.br", TipoUsuario.ALUNO);
        Usuario beatriz = leitor("Beatriz Souza", "987.654.321-09", "SIAPE4410", "beatriz@iftm.edu.br", TipoUsuario.PROFESSOR);
        Usuario carlos = leitor("Carlos Lima", "456.789.123-45", "20261002", "carlos@aluno.iftm.edu.br", TipoUsuario.ALUNO);
        Usuario daniela = leitor("Daniela Meira", "111.222.333-44", "20261003", "daniela@aluno.iftm.edu.br", TipoUsuario.ALUNO);
        Usuario eduardo = leitor("Eduardo Rocha", "555.666.777-88", "SIAPE2205", "eduardo@iftm.edu.br", TipoUsuario.COORDENADOR);
        Usuario fernanda = leitor("Fernanda Alves", "999.888.777-66", "20261004", "fernanda@aluno.iftm.edu.br", TipoUsuario.ALUNO);
        leitor("Helena Santos", "222.333.444-55", "SIAPE3190", "helena@iftm.edu.br", TipoUsuario.PROFESSOR);

        // Acervo
        Livro cleanCode = livro("978-8576082675", "Código Limpo", "Robert C. Martin", "Computação", "Alta Books", 2009, 3);
        Livro ddd = livro("978-8550800653", "Domain-Driven Design", "Eric Evans", "Computação", "Alta Books", 2016, 1);
        Livro algoritmos = livro("978-8535236996", "Algoritmos: Teoria e Prática", "Thomas H. Cormen", "Computação", "Elsevier", 2012, 2);
        Livro domCasmurro = livro("978-8563560704", "Dom Casmurro", "Machado de Assis", "Literatura Brasileira", "Penguin", 1899, 3);
        Livro memorias = livro("978-8582850015", "Memórias Póstumas de Brás Cubas", "Machado de Assis", "Literatura Brasileira", "Penguin", 1881, 2);
        Livro orwell = livro("978-8535914849", "1984", "George Orwell", "Ficção", "Companhia das Letras", 1949, 4);
        Livro sapiens = livro("978-8525432186", "Sapiens: Uma Breve História da Humanidade", "Yuval Noah Harari", "História", "L&PM", 2015, 3);
        Livro senhorAneis = livro("978-8595084759", "O Senhor dos Anéis: A Sociedade do Anel", "J.R.R. Tolkien", "Fantasia", "HarperCollins", 1954, 2);
        Livro calculo = livro("978-8522125838", "Cálculo — Volume 1", "James Stewart", "Matemática", "Cengage", 2017, 4);
        Livro manutencao = livro("978-8535211931", "Redes de Computadores", "Andrew S. Tanenbaum", "Computação", "Pearson", 2011, 1);
        manutencao.colocarEmManutencao(true);

        // 1) Empréstimo em dia com prazo próximo (André levou 2 livros; vence em 2 dias -> ativa notificação RF11)
        emprestar(andre, List.of(cleanCode, domCasmurro), agora.minusDays(5), hoje.plusDays(2), biblio.getNome());

        // 2) Empréstimo atrasado (Carlos levou o único exemplar de DDD há 14 dias; venceu há 5 dias)
        emprestar(carlos, List.of(ddd), agora.minusDays(14), hoje.minusDays(5), biblio.getNome());

        // 3) Empréstimo em dia da professora Beatriz
        emprestar(beatriz, List.of(algoritmos, sapiens), agora.minusDays(4), hoje.plusDays(10), biblio.getNome());

        // 4) Empréstimo já devolvido com atraso -> gerou multa pendente para Daniela
        Emprestimo devolvidoComMulta = emprestar(daniela, List.of(orwell), agora.minusDays(20), hoje.minusDays(10), biblio.getNome());
        ItemEmprestimo itemMultado = devolvidoComMulta.getItens().getFirst();
        itemMultado.registrarDevolucao(hoje.minusDays(4), new BigDecimal("9.00"));
        orwell.devolverExemplar();

        // 5) Reserva ativa: Eduardo aguarda o exemplar único de DDD que está com Carlos
        reservaRepository.save(new Reserva(eduardo, ddd, agora.minusDays(1)));

        // 6) Bloqueio disciplinar vigente em Fernanda
        Bloqueio bloqueio = new Bloqueio();
        bloqueio.setUsuario(fernanda);
        bloqueio.setMotivo("Devolução de exemplar com páginas rasgadas");
        bloqueio.setDataInicio(hoje.minusDays(3));
        bloqueio.setDataFim(hoje.plusDays(12));
        bloqueioRepository.save(bloqueio);

        // Garante uso das demais obras na vitrine
        memorias.getTitulo();
        senhorAneis.getTitulo();
        calculo.getTitulo();

        log.info("Massa de demonstração carregada (logins: admin/admin123 e biblio/biblio123).");
    }

    private Usuario funcionario(String nome, String cpf, String email, TipoUsuario perfil, String login, String senha) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setCpf(cpf);
        u.setEmail(email);
        u.setTipoUsuario(perfil);
        u.setLogin(login);
        u.setSenha(passwordEncoder.encode(senha));
        u.setStatus(StatusUsuario.ATIVO);
        return usuarioRepository.save(u);
    }

    private Usuario leitor(String nome, String cpf, String matricula, String email, TipoUsuario tipo) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setCpf(cpf);
        u.setMatricula(matricula);
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode("aluno123"));
        u.setTipoUsuario(tipo);
        u.setTelefone("(34) 99999-0000");
        u.setStatus(StatusUsuario.ATIVO);
        return usuarioRepository.save(u);
    }

    private Livro livro(String isbn, String titulo, String autor, String categoria, String editora, int ano, int qtd) {
        Livro l = new Livro();
        l.setIsbn(isbn);
        l.setTitulo(titulo);
        l.setAutor(autor);
        l.setCategoria(categoria);
        l.setEditora(editora);
        l.setAnoPublicacao(ano);
        l.alterarQuantidadeExemplares(qtd);
        return livroRepository.save(l);
    }

    private Emprestimo emprestar(Usuario leitor, List<Livro> livros, LocalDateTime retirada,
                                 LocalDate prevista, String responsavel) {
        Emprestimo e = new Emprestimo();
        e.setUsuario(leitor);
        e.setDataEmprestimo(retirada);
        e.setDataDevolucaoPrevista(prevista);
        e.setBibliotecarioResponsavel(responsavel);
        for (Livro l : livros) {
            l.retirarExemplar();
            e.adicionarItem(new ItemEmprestimo(l, prevista));
        }
        return emprestimoRepository.save(e);
    }
}
