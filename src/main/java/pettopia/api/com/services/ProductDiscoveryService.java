package pettopia.api.com.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.ProductDiscoverDTO;
import pettopia.api.com.dtos.ProductDiscoverMetaDTO;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.repositories.ProductRepository;
import pettopia.api.com.repositories.projections.ProductDiscoverRow;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductDiscoveryService {

    @Autowired
    private ProductRepository productRepository;

    // Read from application.properties (default shipped,delivered)
    @Value("${pettopia.completed-statuses:shipped,delivered}")
    private String completedStatusesConfig;

    private List<String> completedStatuses() {
        return Arrays.stream(completedStatusesConfig.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(String::toLowerCase)
                .toList();
    }

    public ProductDiscoverResponseDTO discover(
            String q,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating,
            Long minReviewCount,
            String sort,
            int page,
            int size
    ) {
        if (page < 0) page = 0;
        if (size < 1) size = 20;
        if (size > 100) size = 100;

        var pageable = PageRequest.of(page, size);
        var since30 = LocalDateTime.now().minusDays(30);

        String sortNorm = normalize(sort);

        Page<ProductDiscoverRow> rows =
                "trending".equals(sortNorm)
                        ? productRepository.discoverTrending(
                        q, categoryId, minPrice, maxPrice, minRating, minReviewCount,
                        since30, completedStatuses(), pageable
                )
                        : productRepository.discoverDefault(
                        q, categoryId, minPrice, maxPrice, minRating, minReviewCount,
                        since30, completedStatuses(), pageable
                );

        List<ProductDiscoverDTO> products = rows.getContent().stream().map(this::map).toList();

        ProductDiscoverMetaDTO meta = new ProductDiscoverMetaDTO();
        meta.setQ(q);
        meta.setCategoryId(categoryId);
        meta.setMinPrice(minPrice);
        meta.setMaxPrice(maxPrice);
        meta.setMinRating(minRating);
        meta.setMinReviewCount(minReviewCount);
        meta.setSort(sortNorm);
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(rows.getTotalElements());
        meta.setTotalPages(rows.getTotalPages());
        meta.setGeneratedAt(LocalDateTime.now());


        ProductDiscoverResponseDTO response = new ProductDiscoverResponseDTO();
        response.setMeta(meta);
        response.setProducts(products);
        return response;
    }

    private ProductDiscoverDTO map(ProductDiscoverRow r) {
        ProductDiscoverDTO dto = new ProductDiscoverDTO();
        dto.setProductId(r.getProductId());
        dto.setName(r.getName());
        dto.setDescription(r.getDescription());
        dto.setPrice(r.getPrice());
        dto.setDiscountPrice(r.getDiscountPrice());
        dto.setCategoryId(r.getCategoryId());
        dto.setCategoryName(r.getCategoryName());
        dto.setThumbUrl(r.getThumbUrl());


        dto.setAverageRating(r.getAverageRating() == null ? 0 : r.getAverageRating());
        dto.setReviewCount(r.getReviewCount() == null ? 0 : r.getReviewCount());
        dto.setUnitsSoldLast30Days(r.getUnitsSoldLast30Days() == null ? 0 : r.getUnitsSoldLast30Days());
        return dto;
    }

    private String normalize(String sort) {
        if (sort == null || sort.isBlank()) return "default";
        sort = sort.trim().toLowerCase();
        if (sort.equals("trending")) return "trending";
        return "default";
    }
}
