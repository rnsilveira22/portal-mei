package br.com.meuportalmei.application;

import br.com.meuportalmei.domain.mei.Mei;
import br.com.meuportalmei.domain.mei.MeiRepository;
import br.com.meuportalmei.domain.quote.Quote;
import br.com.meuportalmei.domain.quote.QuoteItem;
import br.com.meuportalmei.domain.receipt.Receipt;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.shared.exception.ApiException;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PdfDocumentService {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MeiRepository meiRepository;

    public PdfDocumentService(MeiRepository meiRepository) {
        this.meiRepository = meiRepository;
    }

    public byte[] generateQuotePdf(Quote quote) {
        Mei mei = requireMei();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font small = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.DARK_GRAY);

            doc.add(new Paragraph("ORÇAMENTO", title));
            doc.add(new Paragraph("Nº " + quote.getNumber(), bold));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Emitente (MEI)", bold));
            doc.add(new Paragraph(nullToEmpty(mei.getLegalName()), normal));
            if (mei.getCnpj() != null) doc.add(new Paragraph("CNPJ: " + mei.getCnpj(), normal));
            doc.add(new Paragraph(formatAddress(mei), normal));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Cliente", bold));
            doc.add(new Paragraph(quote.getClientName(), normal));
            if (quote.getClientDocument() != null) doc.add(new Paragraph("Doc: " + quote.getClientDocument(), normal));
            if (quote.getClientEmail() != null) doc.add(new Paragraph(quote.getClientEmail(), normal));
            if (quote.getClientPhone() != null) doc.add(new Paragraph(quote.getClientPhone(), normal));
            doc.add(new Paragraph(" "));

            if (quote.getValidUntil() != null) {
                doc.add(new Paragraph("Validade: " + quote.getValidUntil().format(DATE_FMT), normal));
            }
            doc.add(new Paragraph("Status: " + quote.getStatus(), normal));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 1.2f, 1.5f, 1.5f});
            addHeader(table, "Descrição");
            addHeader(table, "Qtd");
            addHeader(table, "Unitário");
            addHeader(table, "Total");
            for (QuoteItem item : quote.getItems()) {
                table.addCell(new Phrase(item.getDescription(), normal));
                table.addCell(new Phrase(item.getQuantity().toPlainString(), normal));
                table.addCell(new Phrase(money(item.getUnitPrice()), normal));
                table.addCell(new Phrase(money(item.getTotalPrice()), normal));
            }
            doc.add(table);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Desconto: " + money(quote.getDiscountAmount()), normal));
            doc.add(new Paragraph("Total: " + money(quote.getTotalAmount()), bold));

            if (quote.getNotes() != null && !quote.getNotes().isBlank()) {
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("Observações", bold));
                doc.add(new Paragraph(quote.getNotes(), normal));
            }

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Este documento não substitui nota fiscal.", small));
            doc.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new ApiException("PDF_ERROR", "Falha ao gerar PDF do orçamento", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public byte[] generateReceiptPdf(Receipt receipt) {
        Mei mei = requireMei();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font small = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.DARK_GRAY);

            doc.add(new Paragraph("RECIBO", title));
            doc.add(new Paragraph("Nº " + receipt.getNumber(), bold));
            doc.add(new Paragraph("Data: " + receipt.getIssuedAt().format(DATE_FMT), normal));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Recebido por (MEI)", bold));
            doc.add(new Paragraph(nullToEmpty(mei.getLegalName()), normal));
            if (mei.getCnpj() != null) doc.add(new Paragraph("CNPJ: " + mei.getCnpj(), normal));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Pagador", bold));
            doc.add(new Paragraph(receipt.getPayerName(), normal));
            if (receipt.getPayerDocument() != null) doc.add(new Paragraph("Doc: " + receipt.getPayerDocument(), normal));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Referente a", bold));
            doc.add(new Paragraph(receipt.getDescription(), normal));
            doc.add(new Paragraph("Valor: " + money(receipt.getAmount()), bold));
            if (receipt.getPaymentMethod() != null) {
                doc.add(new Paragraph("Forma de pagamento: " + receipt.getPaymentMethod(), normal));
            }

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Este documento não substitui nota fiscal.", small));
            doc.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new ApiException("PDF_ERROR", "Falha ao gerar PDF do recibo", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private Mei requireMei() {
        return meiRepository.findById(SecurityUtils.currentMeiId())
                .orElseThrow(() -> new ApiException("MEI_NOT_FOUND", "MEI não encontrado", HttpStatus.NOT_FOUND));
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        cell.setBackgroundColor(new Color(230, 230, 230));
        table.addCell(cell);
    }

    private String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(value == null ? BigDecimal.ZERO : value);
    }

    private String formatAddress(Mei mei) {
        StringBuilder sb = new StringBuilder();
        if (mei.getAddressStreet() != null) sb.append(mei.getAddressStreet());
        if (mei.getAddressNumber() != null) sb.append(", ").append(mei.getAddressNumber());
        if (mei.getAddressCity() != null) sb.append(" - ").append(mei.getAddressCity());
        if (mei.getAddressState() != null) sb.append("/").append(mei.getAddressState());
        if (mei.getAddressZip() != null) sb.append(" CEP ").append(mei.getAddressZip());
        return sb.toString();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
