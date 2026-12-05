package org.iftm.modelo_api_rest.services;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.iftm.modelo_api_rest.entities.Emprestimo;
import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/** Gera o comprovante de empréstimo em PDF (recibo para impressão/download). */
@Component
public class ComprovantePdfGenerator {

    static {
        System.setProperty("java.awt.headless", "true");
    }

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] gerar(Emprestimo emprestimo, LocalDateTime emitidoEm) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font fTitulo = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(16, 38, 79));
            Font fSub = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
            Font fSecao = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(16, 38, 79));
            Font fCorpo = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            Font fNegrito = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);

            Paragraph cabecalho = new Paragraph("BIBLIOTECAR — BIBLIOTECA AURORA DO SABER", fTitulo);
            cabecalho.setSpacingAfter(2);
            doc.add(cabecalho);

            Paragraph protocolo = new Paragraph(
                    "Comprovante de Empréstimo nº " + emprestimo.getCodigoEmprestimo() + "  •  Emitido em " + DATA_HORA.format(emitidoEm),
                    fSub);
            protocolo.setSpacingAfter(18);
            doc.add(protocolo);

            Usuario u = emprestimo.getUsuario();
            doc.add(secao("Dados do Leitor", fSecao));
            doc.add(new Paragraph("Nome: " + u.getNome() + " (" + u.getTipoUsuario() + ")", fCorpo));
            doc.add(new Paragraph("CPF: " + u.getCpf()
                    + (u.getMatricula() != null ? "   |   Matrícula: " + u.getMatricula() : ""), fCorpo));
            doc.add(espaco(12));

            doc.add(secao("Dados da Operação", fSecao));
            doc.add(new Paragraph("Data da retirada: " + DATA_HORA.format(emprestimo.getDataEmprestimo()), fCorpo));
            doc.add(new Paragraph("Devolução prevista: " + DATA.format(emprestimo.getDataDevolucaoPrevista()), fNegrito));
            doc.add(new Paragraph("Atendente responsável: "
                    + (emprestimo.getBibliotecarioResponsavel() != null ? emprestimo.getBibliotecarioResponsavel() : "-"),
                    fCorpo));
            doc.add(espaco(14));

            doc.add(secao("Exemplares Retirados (" + emprestimo.getItens().size() + ")", fSecao));
            PdfPTable tabela = new PdfPTable(new float[] { 1.1f, 4.5f, 3f, 2f });
            tabela.setWidthPercentage(100);
            tabela.setSpacingBefore(6);
            celulaCabecalho(tabela, "Item", fNegrito);
            celulaCabecalho(tabela, "Título", fNegrito);
            celulaCabecalho(tabela, "Autor", fNegrito);
            celulaCabecalho(tabela, "Devolver até", fNegrito);

            for (ItemEmprestimo item : emprestimo.getItens()) {
                celula(tabela, "#" + item.getCodigoItemEmprestimo(), fCorpo);
                celula(tabela, item.getLivro().getTitulo(), fCorpo);
                celula(tabela, item.getLivro().getAutor(), fCorpo);
                celula(tabela, DATA.format(item.getDataDevolucaoPrevista()), fCorpo);
            }
            doc.add(tabela);

            Paragraph rodape = new Paragraph(
                    "\nA devolução após a data prevista está sujeita a multa diária conforme o regulamento da biblioteca.",
                    fSub);
            rodape.setSpacingBefore(18);
            doc.add(rodape);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar o comprovante em PDF.", e);
        }
    }

    private Paragraph secao(String texto, Font fonte) {
        Paragraph p = new Paragraph(texto, fonte);
        p.setSpacingAfter(4);
        return p;
    }

    private Paragraph espaco(float pontos) {
        Paragraph p = new Paragraph(" ");
        p.setLeading(pontos);
        return p;
    }

    private void celulaCabecalho(PdfPTable t, String texto, Font fonte) {
        PdfPCell c = new PdfPCell(new Phrase(texto, fonte));
        c.setBackgroundColor(new Color(238, 243, 251));
        c.setPadding(6);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        t.addCell(c);
    }

    private void celula(PdfPTable t, String texto, Font fonte) {
        PdfPCell c = new PdfPCell(new Phrase(texto, fonte));
        c.setPadding(6);
        t.addCell(c);
    }
}
