package pettopia.api.com.services;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.ProductDiscoverDTO;
import pettopia.api.com.dtos.ProductDiscoverMetaDTO;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.exceptions.PdfGenerationException;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ProductDiscoverPdfService {

    private static final float MARGIN = 40f;
    private static final float FONT_SIZE = 9f;
    private static final float HEADER_FONT_SIZE = 14f;
    private static final float LINE_HEIGHT = 14f;

    // PDFBox 3.x fonts
    private static final PDFont FONT_REG = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDFont FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public byte[] generate(ProductDiscoverResponseDTO data) {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);
            float y = page.getMediaBox().getHeight() - MARGIN;

            // ===== Header =====
            y = writeLine(cs, "Pettopia – Product Discovery Report", MARGIN, y, FONT_BOLD, HEADER_FONT_SIZE);
            y -= 6;

            String generated = "Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            y = writeLine(cs, generated, MARGIN, y, FONT_REG, 10f);
            y -= 10;

            y = writeMeta(cs, data.getMeta(), y);
            y -= 10;

            // ===== Table =====
            y = writeLine(cs, "Results", MARGIN, y, FONT_BOLD, 11f);
            y -= 8;

            float[] colW = new float[]{35, 170, 95, 55, 45, 50, 65};
            String[] headers = new String[]{"ID", "Name", "Category", "Price", "Rating", "Reviews", "Sold(30d)"};

            y = drawRow(cs, page, MARGIN, y, colW, headers, true);
            y -= 2;

            List<ProductDiscoverDTO> products = data.getProducts();

            for (ProductDiscoverDTO p : products) {
                // new page if near bottom
                if (y < 80) {
                    cs.close();
                    page = new PDPage(PDRectangle.LETTER);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = page.getMediaBox().getHeight() - MARGIN;

                    // redraw table header on new page
                    y = drawRow(cs, page, MARGIN, y, colW, headers, true);
                    y -= 2;
                }

                y = drawRow(cs, page, MARGIN, y, colW, rowFor(p), false);
                y -= 2;
            }

            cs.close();

            // page numbers
            addPageNumbers(doc);

            doc.save(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new PdfGenerationException("Failed to generate PDF report", e);
        }
    }

    private String[] rowFor(ProductDiscoverDTO p) {
        return new String[]{
                p.getProductId() == null ? "" : String.valueOf(p.getProductId()),
                truncate(p.getName(), 45),
                truncate(p.getCategoryName(), 22),
                money(p.getPrice()),
                String.format("%.1f", p.getAverageRating()),
                String.valueOf(p.getReviewCount()),
                String.valueOf(p.getUnitsSoldLast30Days())
        };
    }

    private float writeMeta(PDPageContentStream cs, ProductDiscoverMetaDTO meta, float y) throws Exception {
        if (meta == null) return y;

        y = writeLine(cs, "Filters:", MARGIN, y, FONT_BOLD, 10f);

        String line1 = "q=" + dash(meta.getQ())
                + ", categoryId=" + dash(meta.getCategoryId())
                + ", minPrice=" + dash(meta.getMinPrice())
                + ", maxPrice=" + dash(meta.getMaxPrice())
                + ", minRating=" + dash(meta.getMinRating())
                + ", minReviewCount=" + dash(meta.getMinReviewCount());

        y = writeLine(cs, line1, MARGIN, y, FONT_REG, 9.5f);

        String line2 = "sort=" + dash(meta.getSort())
                + ", page=" + meta.getPage()
                + ", size=" + meta.getSize()
                + ", totalElements=" + meta.getTotalElements()
                + ", totalPages=" + meta.getTotalPages();

        y = writeLine(cs, line2, MARGIN, y, FONT_REG, 9.5f);

        return y;
    }

    private float drawRow(PDPageContentStream cs, PDPage page, float x, float y, float[] widths, String[] values, boolean header) throws Exception {
        float startX = x;
        float size = header ? 9.5f : FONT_SIZE;
        PDFont font = header ? FONT_BOLD : FONT_REG;

        for (int i = 0; i < values.length; i++) {
            String text = values[i] == null ? "" : values[i];
            text = sanitize(text);

            writeText(cs, text, startX, y, font, size);
            startX += widths[i];
        }
        return y - LINE_HEIGHT;
    }

    private float writeLine(PDPageContentStream cs, String text, float x, float y, PDFont font, float size) throws Exception {
        writeText(cs, sanitize(text), x, y, font, size);
        return y - LINE_HEIGHT;
    }

    private void writeText(PDPageContentStream cs, String text, float x, float y, PDFont font, float size) throws Exception {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void addPageNumbers(PDDocument doc) throws Exception {
        int total = doc.getNumberOfPages();
        for (int i = 0; i < total; i++) {
            PDPage p = doc.getPage(i);
            try (PDPageContentStream cs = new PDPageContentStream(doc, p, PDPageContentStream.AppendMode.APPEND, true)) {
                String text = "Page " + (i + 1) + " of " + total;
                cs.beginText();
                cs.setFont(FONT_REG, 9f);
                cs.newLineAtOffset(p.getMediaBox().getWidth() - MARGIN - 85, 30);
                cs.showText(text);
                cs.endText();
            }
        }
    }

    // Avoid encoding issues with € on standard fonts
    private String money(java.math.BigDecimal bd) {
        if (bd == null) return "";
        return "EUR " + bd.toPlainString();
    }

    private String dash(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 1)) + "...";
    }

    // Standard14 fonts don’t support all Unicode; keep it safe.
    private String sanitize(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace("\r", " ");
    }
}
