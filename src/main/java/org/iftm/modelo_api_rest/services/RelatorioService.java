package org.iftm.modelo_api_rest.services;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.LivroRepository;
import org.iftm.modelo_api_rest.repositories.UsuarioRepository;
import org.iftm.modelo_api_rest.security.UsuarioAutenticado;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * UC008 — Gerar Relatórios (Usuários, Livros e Movimentações) com pré-visualização
 * e exportação em PDF e Excel (.xls SpreadsheetML):
 * <ul>
 *   <li>RN01: acesso exclusivo ao Administrador (garantido também no SecurityConfig);</li>
 *   <li>RN02: inclui data e hora de geração e operador;</li>
 *   <li>RN03: omite dados de usuários com bloqueio vigente.</li>
 * </ul>
 */
@Service
public class RelatorioService {

    static {
        System.setProperty("java.awt.headless", "true");
    }

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public enum TipoRelatorio {
        USUARIOS, LIVROS, MOVIMENTACOES
    }

    public record RelatorioDados(
            String titulo,
            LocalDateTime geradoEm,
            String operador,
            List<String> colunas,
            List<List<String>> linhas) {
    }

    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final BloqueioRepository bloqueioRepository;
    private final UsuarioAutenticado autenticado;
    private final Clock clock;

    public RelatorioService(UsuarioRepository usuarioRepository,
                            LivroRepository livroRepository,
                            ItemEmprestimoRepository itemRepository,
                            BloqueioRepository bloqueioRepository,
                            UsuarioAutenticado autenticado,
                            Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.itemRepository = itemRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.autenticado = autenticado;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public RelatorioDados gerarDados(TipoRelatorio tipo, LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new RegraNegocioException("A data final do período não pode ser anterior à data inicial.");
        }
        LocalDate hoje = LocalDate.now(clock);
        LocalDateTime geradoEm = LocalDateTime.now(clock);

        RelatorioDados dados = switch (tipo) {
            case USUARIOS -> relatorioUsuarios(hoje, geradoEm, inicio, fim);
            case LIVROS -> relatorioLivros(geradoEm);
            case MOVIMENTACOES -> relatorioMovimentacoes(hoje, geradoEm, inicio, fim);
        };

        if (dados.linhas().isEmpty()) {
            throw new RegraNegocioException("Não há registros disponíveis para o período informado.");
        }
        return dados;
    }

    @Transactional(readOnly = true)
    public byte[] exportarPdf(TipoRelatorio tipo, LocalDate inicio, LocalDate fim) {
        RelatorioDados d = gerarDados(tipo, inicio, fim);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font fTitulo = new Font(Font.HELVETICA, 15, Font.BOLD, new Color(13, 34, 71));
            Font fSub = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);
            Font fCab = new Font(Font.HELVETICA, 9, Font.BOLD, new Color(13, 34, 71));
            Font fCel = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

            doc.add(new Paragraph("BIBLIOTECAR — Biblioteca Aurora do Saber", fTitulo));
            Paragraph sub = new Paragraph(
                    d.titulo() + "  •  Gerado em " + DATA_HORA.format(d.geradoEm()) + " por " + d.operador(), fSub);
            sub.setSpacingAfter(14);
            doc.add(sub);

            PdfPTable tabela = new PdfPTable(d.colunas().size());
            tabela.setWidthPercentage(100);
            for (String col : d.colunas()) {
                PdfPCell c = new PdfPCell(new Phrase(col, fCab));
                c.setBackgroundColor(new Color(238, 243, 251));
                c.setPadding(6);
                c.setHorizontalAlignment(Element.ALIGN_LEFT);
                tabela.addCell(c);
            }
            for (List<String> linha : d.linhas()) {
                for (String valor : linha) {
                    PdfPCell c = new PdfPCell(new Phrase(valor != null ? valor : "-", fCel));
                    c.setPadding(5);
                    tabela.addCell(c);
                }
            }
            doc.add(tabela);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Falha na geração do relatório em PDF.", e);
        }
    }

    /** Gera planilha SpreadsheetML XML (.xls), aberta nativamente pelo Microsoft Excel e LibreOffice. */
    @Transactional(readOnly = true)
    public byte[] exportarExcel(TipoRelatorio tipo, LocalDate inicio, LocalDate fim) {
        RelatorioDados d = gerarDados(tipo, inicio, fim);
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        sb.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
          .append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        sb.append("<Styles>")
          .append("<Style ss:ID=\"titulo\"><Font ss:Bold=\"1\" ss:Size=\"12\"/></Style>")
          .append("<Style ss:ID=\"cab\"><Font ss:Bold=\"1\"/><Interior ss:Color=\"#EEF3FB\" ss:Pattern=\"Solid\"/></Style>")
          .append("</Styles>\n");
        sb.append("<Worksheet ss:Name=\"Relatorio\"><Table>\n");
        sb.append("<Row><Cell ss:StyleID=\"titulo\"><Data ss:Type=\"String\">")
          .append(escXml("Bibliotecar — " + d.titulo() + " (Gerado em " + DATA_HORA.format(d.geradoEm()) + ")"))
          .append("</Data></Cell></Row>\n");
        sb.append("<Row>");
        for (String col : d.colunas()) {
            sb.append("<Cell ss:StyleID=\"cab\"><Data ss:Type=\"String\">").append(escXml(col)).append("</Data></Cell>");
        }
        sb.append("</Row>\n");
        for (List<String> linha : d.linhas()) {
            sb.append("<Row>");
            for (String v : linha) {
                sb.append("<Cell><Data ss:Type=\"String\">").append(escXml(v != null ? v : "")).append("</Data></Cell>");
            }
            sb.append("</Row>\n");
        }
        sb.append("</Table></Worksheet></Workbook>");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private RelatorioDados relatorioUsuarios(LocalDate hoje, LocalDateTime geradoEm, LocalDate ini, LocalDate fim) {
        List<List<String>> linhas = usuarioRepository.listarSemBloqueioVigente(hoje).stream()
                .filter(u -> noPeriodo(u.getDataCadastro(), ini, fim))
                .map(u -> List.of(
                        String.valueOf(u.getCodigoUsuario()),
                        u.getNome(),
                        u.getCpf(),
                        u.getEmail(),
                        u.getTipoUsuario().name(),
                        u.getStatus().name(),
                        DATA.format(u.getDataCadastro())))
                .toList();
        return new RelatorioDados("Relatório de Usuários (exceto bloqueados)", geradoEm, autenticado.nome(),
                List.of("Código", "Nome", "CPF", "E-mail", "Perfil", "Status", "Cadastro"), linhas);
    }

    private RelatorioDados relatorioLivros(LocalDateTime geradoEm) {
        List<List<String>> linhas = livroRepository.findAll(Sort.by("titulo")).stream()
                .map(l -> List.of(
                        String.valueOf(l.getCodigo()),
                        l.getTitulo(),
                        l.getAutor(),
                        l.getCategoria() != null ? l.getCategoria() : "-",
                        l.getExemplaresDisponiveis() + " / " + l.getQuantidadeExemplares(),
                        l.getStatus().name()))
                .toList();
        return new RelatorioDados("Relatório Geral do Acervo", geradoEm, autenticado.nome(),
                List.of("Código", "Título", "Autor", "Categoria", "Livres / Total", "Situação"), linhas);
    }

    private RelatorioDados relatorioMovimentacoes(LocalDate hoje, LocalDateTime geradoEm, LocalDate ini, LocalDate fim) {
        List<ItemEmprestimo> itens = itemRepository
                .buscar(null, false, false, null, null, hoje, PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "codigoItemEmprestimo")))
                .getContent();

        List<List<String>> linhas = itens.stream()
                .filter(i -> {
                    Usuario u = i.getEmprestimo().getUsuario();
                    boolean bloqueado = bloqueioRepository.existeBloqueioVigente(u.getCodigoUsuario(), hoje);
                    return !bloqueado && noPeriodo(i.getEmprestimo().getDataEmprestimo().toLocalDate(), ini, fim);
                })
                .map(i -> List.of(
                        "#" + i.getEmprestimo().getCodigoEmprestimo(),
                        i.getEmprestimo().getUsuario().getNome(),
                        i.getLivro().getTitulo(),
                        DATA.format(i.getEmprestimo().getDataEmprestimo().toLocalDate()),
                        DATA.format(i.getDataDevolucaoPrevista()),
                        i.getDataDevolucaoReal() != null ? DATA.format(i.getDataDevolucaoReal()) : "Em aberto",
                        i.isAtrasado(hoje) ? "ATRASADO" : i.getStatus().name(),
                        "R$ " + i.getMultaGerada()))
                .toList();
        return new RelatorioDados("Relatório de Movimentações", geradoEm, autenticado.nome(),
                List.of("Empréstimo", "Leitor", "Livro", "Retirada", "Previsto", "Devolução", "Situação", "Multa"), linhas);
    }

    private boolean noPeriodo(LocalDate data, LocalDate ini, LocalDate fim) {
        if (ini != null && data.isBefore(ini)) return false;
        if (fim != null && data.isAfter(fim)) return false;
        return true;
    }

    private String escXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
