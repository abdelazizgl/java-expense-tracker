package gestiondepenses.service;

import gestiondepenses.model.Operation;
import gestiondepenses.model.OperationType;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.awt.Color;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfExportService {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void exportOperations(File outFile, String username, LocalDate from, LocalDate to, List<Operation> ops) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDType1Font fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float tableWidth = page.getMediaBox().getWidth() - 2 * margin;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                // ===== HEADER SECTION =====
                cs.setNonStrokingColor(new Color(37, 99, 235));
                cs.addRect(margin, y - 80, tableWidth, 80);
                cs.fill();

                cs.beginText();
                cs.setNonStrokingColor(Color.WHITE);
                cs.setFont(fontBold, 24);
                cs.newLineAtOffset(margin + 20, y - 35);
                cs.showText("RAPPORT FINANCIER");
                cs.endText();

                cs.beginText();
                cs.setFont(font, 12);
                cs.newLineAtOffset(margin + 20, y - 55);
                cs.showText("Utilisateur: " + safe(username));
                cs.endText();

                cs.beginText();
                cs.setFont(font, 12);
                cs.newLineAtOffset(margin + 20, y - 70);
                cs.showText("Periode: " + from.format(DF) + " au " + to.format(DF));
                cs.endText();

                y -= 100;

                // ===== STATISTICS BOX =====
                double totalRevenu = ops.stream()
                        .filter(o -> o.getType() == OperationType.REVENU)
                        .mapToDouble(Operation::getAmount).sum();

                double totalDepense = ops.stream()
                        .filter(o -> o.getType() == OperationType.DEPENSE)
                        .mapToDouble(Operation::getAmount).sum();

                double solde = totalRevenu - totalDepense;

                float boxWidth = (tableWidth - 40) / 3;
                float boxHeight = 70;
                float boxY = y - boxHeight;

                Color green = new Color(34, 197, 94);
                Color red = new Color(239, 68, 68);
                Color blue = new Color(59, 130, 246);

                // Pastel backgrounds (NO alpha)
                Color greenBg = new Color(220, 252, 231);
                Color redBg = new Color(254, 226, 226);
                Color blueBg = new Color(219, 234, 254);

                drawStatBox(cs, margin, boxY, boxWidth, boxHeight,
                        "REVENUS", String.format("%.2f DH", totalRevenu),
                        green, greenBg, fontBold, font);

                drawStatBox(cs, margin + boxWidth + 20, boxY, boxWidth, boxHeight,
                        "DEPENSES", String.format("%.2f DH", totalDepense),
                        red, redBg, fontBold, font);

                drawStatBox(cs, margin + 2 * boxWidth + 40, boxY, boxWidth, boxHeight,
                        "SOLDE", String.format("%.2f DH", solde),
                        blue, blueBg, fontBold, font);

                y = boxY - 30;

                // ===== TABLE =====
                float rowHeight = 25f;
                float[] colW = new float[]{90, 90, 130, 100, tableWidth - 410};
                String[] headers = new String[]{"Date", "Type", "Categorie", "Montant", "Note"};

                y = drawTableHeader(cs, margin, y, tableWidth, rowHeight, colW, headers, fontBold);

                boolean alternate = false;
                for (Operation o : ops) {
                    String[] row = new String[]{
                            o.getDate().format(DF),
                            safe(o.getType().toString()),
                            safe(o.getCategory().toString()),
                            String.format("%.2f DH", o.getAmount()),
                            safe(o.getNote())
                    };

                    if (y - rowHeight < margin) break;

                    y = drawTableRow(cs, margin, y, colW, row, font, alternate);
                    alternate = !alternate;
                }

                // ===== FOOTER =====
                y -= 20;
                cs.setNonStrokingColor(new Color(100, 116, 139));
                cs.beginText();
                cs.setFont(font, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Document genere le " + LocalDate.now().format(DF) + " - " + ops.size() + " transactions");
                cs.endText();
            }

            doc.save(outFile);
        }
    }

    private void drawStatBox(PDPageContentStream cs, float x, float y, float width, float height,
                             String label, String value, Color mainColor, Color bgColor,
                             PDType1Font fontBold, PDType1Font font) throws Exception {

        // Background (pastel)
        cs.setNonStrokingColor(bgColor);
        cs.addRect(x, y, width, height);
        cs.fill();

        // Border
        cs.setStrokingColor(mainColor);
        cs.setLineWidth(2);
        cs.addRect(x, y, width, height);
        cs.stroke();

        // Label (dark muted)
        cs.beginText();
        cs.setNonStrokingColor(new Color(71, 85, 105));
        cs.setFont(font, 11);
        cs.newLineAtOffset(x + 15, y + height - 25);
        cs.showText(label);
        cs.endText();

        // Value (strong main color) -> now ALWAYS visible
        cs.beginText();
        cs.setNonStrokingColor(mainColor);
        cs.setFont(fontBold, 18);
        cs.newLineAtOffset(x + 15, y + height - 50);
        cs.showText(value);
        cs.endText();
    }

    private float drawTableHeader(PDPageContentStream cs, float x, float y, float tableWidth,
                                  float rowHeight, float[] colW, String[] headers, PDType1Font fontBold) throws Exception {
        float startX = x;
        float startY = y;

        cs.setNonStrokingColor(new Color(51, 65, 85));
        cs.addRect(startX, startY - rowHeight, tableWidth, rowHeight);
        cs.fill();

        for (int i = 0; i < colW.length; i++) {
            float w = colW[i];

            cs.setStrokingColor(new Color(100, 116, 139));
            cs.setLineWidth(1);
            cs.addRect(startX, startY - rowHeight, w, rowHeight);
            cs.stroke();

            String text = (i < headers.length) ? headers[i] : "";
            cs.beginText();
            cs.setNonStrokingColor(Color.WHITE);
            cs.setFont(fontBold, 11);
            cs.newLineAtOffset(startX + 8, startY - 17);
            cs.showText(text);
            cs.endText();

            startX += w;
        }

        return y - rowHeight;
    }

    private float drawTableRow(PDPageContentStream cs, float x, float y, float[] colW,
                               String[] cells, PDType1Font font, boolean alternate) throws Exception {
        float startX = x;
        float startY = y;
        float rowHeight = 25f;

        if (alternate) {
            cs.setNonStrokingColor(new Color(248, 250, 252));
            float totalWidth = 0;
            for (float w : colW) totalWidth += w;
            cs.addRect(startX, startY - rowHeight, totalWidth, rowHeight);
            cs.fill();
        }

        for (int i = 0; i < colW.length; i++) {
            float w = colW[i];

            cs.setStrokingColor(new Color(226, 232, 240));
            cs.setLineWidth(0.5f);
            cs.addRect(startX, startY - rowHeight, w, rowHeight);
            cs.stroke();

            String text = (i < cells.length) ? safe(cells[i]) : "";
            text = cut(text, w, font, 10);

            cs.beginText();
            cs.setNonStrokingColor(Color.BLACK);
            cs.setFont(font, 10);
            cs.newLineAtOffset(startX + 8, startY - 16);
            cs.showText(text);
            cs.endText();

            startX += w;
        }

        return y - rowHeight;
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace("\r", " ");
    }

    private String cut(String s, float cellWidth, PDType1Font font, int fontSize) throws Exception {
        if (s == null) return "";
        float max = cellWidth - 16;
        while (font.getStringWidth(s) / 1000f * fontSize > max && s.length() > 0) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
