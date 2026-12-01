package com.bank.util;

import com.bank.model.Txn;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;

/** Builds the PDF account statement (uses the OpenPDF library). */
public final class PdfUtil {
    private PdfUtil() { }

    public static void statement(OutputStream out, String holder, String accountNo,
                                 BigDecimal balance, List<Txn> list) throws IOException {
        try {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font title = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font head = new Font(Font.HELVETICA, 10, Font.BOLD);
            Font body = new Font(Font.HELVETICA, 10, Font.NORMAL);

            doc.add(new Paragraph("Gramin Bank - Account Statement", title));
            doc.add(new Paragraph("Account holder: " + holder, body));
            doc.add(new Paragraph("Account no: " + accountNo, body));
            doc.add(new Paragraph("Current balance: Rs. " + balance, body));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[] {3f, 2.2f, 3f, 2f});
            table.setWidthPercentage(100);
            for (String h : new String[] {"Date", "Type", "Details", "Amount (Rs.)"}) {
                table.addCell(new Phrase(h, head));
            }
            for (Txn t : list) {
                boolean credit = t.type().equals("DEPOSIT") || t.type().equals("TRANSFER_IN");
                table.addCell(new Phrase(String.valueOf(t.createdAt()), body));
                table.addCell(new Phrase(t.type(), body));
                table.addCell(new Phrase(String.valueOf(t.description()), body));
                table.addCell(new Phrase((credit ? "+" : "-") + t.amount(), body));
            }
            doc.add(table);
            doc.close();
        } catch (Exception e) {
            throw new IOException("Could not build PDF", e);
        }
    }
}
