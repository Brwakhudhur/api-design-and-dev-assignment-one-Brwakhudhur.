package pettopia.api.com.controllers;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.services.ProductDiscoverPdfService;
import pettopia.api.com.services.ProductDiscoveryService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductDiscoveryController {

    private static final String APPLICATION_PDF_VALUE = "application/pdf";

    @Autowired
    private ProductDiscoveryService discoveryService;

    @Autowired
    private ProductDiscoverPdfService pdfService;

    // JSON + XML
    @GetMapping(
            value = "/discover",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }
    )
    public ResponseEntity<ProductDiscoverResponseDTO> discoverJsonOrXml(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer categoryId,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "minPrice must be >= 0")
            BigDecimal minPrice,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "maxPrice must be >= 0")
            BigDecimal maxPrice,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "minRating must be >= 0")
            @DecimalMax(value = "5.0", message = "minRating must be <= 5")
            Double minRating,

            @RequestParam(required = false)
            @Min(value = 0, message = "minReviewCount must be >= 0")
            Long minReviewCount,

            @RequestParam(required = false, defaultValue = "default") String sort,

            @RequestParam(required = false, defaultValue = "0")
            @Min(value = 0, message = "page must be >= 0")
            int page,

            @RequestParam(required = false, defaultValue = "20")
            @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100")
            int size
    ) {
        // logical validation
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }

        ProductDiscoverResponseDTO result =
                discoveryService.discover(q, categoryId, minPrice, maxPrice, minRating, minReviewCount, sort, page, size);

        return ResponseEntity.ok(result);
    }

    // PDF
    @GetMapping(
            value = "/discover",
            produces = APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> discoverPdf(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer categoryId,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "minPrice must be >= 0")
            BigDecimal minPrice,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "maxPrice must be >= 0")
            BigDecimal maxPrice,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "minRating must be >= 0")
            @DecimalMax(value = "5.0", message = "minRating must be <= 5")
            Double minRating,

            @RequestParam(required = false)
            @Min(value = 0, message = "minReviewCount must be >= 0")
            Long minReviewCount,

            @RequestParam(required = false, defaultValue = "default") String sort,

            @RequestParam(required = false, defaultValue = "0")
            @Min(value = 0, message = "page must be >= 0")
            int page,

            @RequestParam(required = false, defaultValue = "20")
            @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100")
            int size
    ) {
        // logical validation
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }

        ProductDiscoverResponseDTO data =
                discoveryService.discover(q, categoryId, minPrice, maxPrice, minRating, minReviewCount, sort, page, size);

        byte[] pdf = pdfService.generate(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=product-discovery.pdf")
                .contentType(MediaType.parseMediaType(APPLICATION_PDF_VALUE))
                .body(pdf);
    }
}
