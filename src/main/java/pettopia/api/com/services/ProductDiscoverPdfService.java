package pettopia.api.com.services;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.ProductDiscoverDTO;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.exceptions.PdfGenerationException;

import java.io.ByteArrayOutputStream;

@Service
public class ProductDiscoverPdfService {

    @Autowired
    private ResourceLoader resourceLoader;

    public byte[] generate(ProductDiscoverResponseDTO data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document doc = new Document(PageSize.A4.rotate(), 20, 20, 20, 20);
            PdfWriter.getInstance(doc, out);
            doc.open();

            // Title
            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("Product Discovery Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(Chunk.NEWLINE);

            // Meta
            var meta = data.getMeta();
            Font metaFont = new Font(Font.HELVETICA, 10);
            doc.add(new Paragraph("Generated At: " + meta.getGeneratedAt(), metaFont));
            doc.add(new Paragraph("Query: " + meta.getQ(), metaFont));
            doc.add(new Paragraph("Sort: " + meta.getSort() + " | Page: " + meta.getPage() + " | Size: " + meta.getSize(), metaFont));
            doc.add(new Paragraph("Total Elements: " + meta.getTotalElements() + " | Total Pages: " + meta.getTotalPages(), metaFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(9);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.4f, 1.0f, 2.4f, 2.0f, 1.3f, 1.3f, 1.2f, 1.2f, 1.5f});

            addHeader(table, "Image");
            addHeader(table, "ID");
            addHeader(table, "Name");
            addHeader(table, "Category");
            addHeader(table, "Price");
            addHeader(table, "Discount");
            addHeader(table, "Avg Rating");
            addHeader(table, "Reviews");
            addHeader(table, "Sold(30d)");

            for (ProductDiscoverDTO p : data.getProducts()) {
                // ✅ Image cell
                PdfPCell imgCell = buildImageCell(p.getThumbUrl());
                table.addCell(imgCell);

                table.addCell(safe(p.getProductId()));
                table.addCell(safe(p.getName()));
                table.addCell(safe(p.getCategoryName()));
                table.addCell(safe(p.getPrice()));
                table.addCell(safe(p.getDiscountPrice()));
                table.addCell(String.valueOf(p.getAverageRating()));
                table.addCell(String.valueOf(p.getReviewCount()));
                table.addCell(String.valueOf(p.getUnitsSoldLast30Days()));
            }

            doc.add(table);
            doc.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new PdfGenerationException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }

    private PdfPCell buildImageCell(String thumbUrl) {
        try {
            if (thumbUrl == null || thumbUrl.isBlank()) {
                return new PdfPCell(new Phrase("N/A"));
            }

            // thumbUrl example: "/images/thumbs/6/6.jpg"
            Resource res = resourceLoader.getResource("classpath:/static" + thumbUrl);

            if (!res.exists()) {
                return new PdfPCell(new Phrase("N/A"));
            }

            byte[] bytes = res.getInputStream().readAllBytes();
            Image img = Image.getInstance(bytes);

            img.scaleToFit(55, 55);
            PdfPCell cell = new PdfPCell(img, true);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(4);
            return cell;

        } catch (Exception ex) {
            return new PdfPCell(new Phrase("N/A"));
        }
    }

    private void addHeader(PdfPTable table, String text) {
        Font font = new Font(Font.HELVETICA, 11, Font.BOLD);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6);
        table.addCell(cell);
    }

    private String safe(Object v) {
        return v == null ? "" : String.valueOf(v);
    }
}
