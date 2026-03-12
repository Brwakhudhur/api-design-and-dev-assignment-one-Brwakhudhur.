package pettopia.api.com.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.ProductDiscoverRequest;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.service.ProductDiscoverPdfService;
import pettopia.api.com.service.ProductDiscoveryService;
import pettopia.api.com.utils.SortValidator;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductDiscoveryController {

    private static final String APPLICATION_PDF_VALUE = "application/pdf";

    @Autowired
    private ProductDiscoveryService discoveryService;

    @Autowired
    private ProductDiscoverPdfService pdfService;

    @GetMapping(value="/discover", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<ProductDiscoverResponseDTO> discoverJsonOrXml(
            @Valid @ModelAttribute ProductDiscoverRequest req,
            @RequestParam(required = false) String sort
    ) {
        // Normalize sort parameter using SortValidator
        String sortNorm = SortValidator.normalize(sort);

        ProductDiscoverResponseDTO result = discoveryService.discover(
                req.getQ(),
                req.getCategoryId(),
                req.getMinPrice(),
                req.getMaxPrice(),
                req.getMinRating(),
                req.getMinReviewCount(),
                sortNorm, // Use normalized sort
                req.getPage(),
                req.getSize()
        );
        return ResponseEntity.ok(result);
    }



    @GetMapping(value = "/discover", produces = APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> discoverPdf(
            @Valid @ModelAttribute ProductDiscoverRequest req
    ) {
        // Normalize sort parameter using SortValidator
        String sortNorm = SortValidator.normalize(req.getSort());

        ProductDiscoverResponseDTO data = discoveryService.discover(
                req.getQ(),
                req.getCategoryId(),
                req.getMinPrice(),
                req.getMaxPrice(),
                req.getMinRating(),
                req.getMinReviewCount(),
                sortNorm,
                req.getPage(),
                req.getSize()
        );

        byte[] pdf = pdfService.generate(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=product-discovery.pdf")
                .contentType(MediaType.parseMediaType(APPLICATION_PDF_VALUE))
                .body(pdf);
    }
}
