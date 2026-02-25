package pettopia.api.com.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pettopia.api.com.entities.Product;
import pettopia.api.com.repositories.projections.ProductDiscoverRow;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("""
    select
      p.productId as productId,
      p.name as name,
      p.description as description,
      p.price as price,
      p.discountPrice as discountPrice,
      p.thumbUrl as thumbUrl,
      c.categoryId as categoryId,
      c.name as categoryName,
      coalesce(avg(r.rating), 0.0) as averageRating,
      count(distinct r.reviewId) as reviewCount,
      coalesce(sum(case
        when o.orderDate >= :since30 and lower(trim(coalesce(os.status,''))) in :completedStatuses
        then oi.quantity else 0 end), 0L) as unitsSoldLast30Days
    from Product p
      join p.category c
      left join p.reviews r
      left join p.orderItems oi
      left join oi.order o
      left join o.orderStatus os
    where coalesce(p.isActive, true) = true
      and coalesce(p.discontinued, false) = false
      and (
        :q is null
        or lower(p.name) like lower(concat('%', :q, '%'))
        or lower(cast(p.description as string)) like lower(concat('%', :q, '%'))
      )
      and (:categoryId is null or c.categoryId = :categoryId)
      and (:minPrice is null or p.price >= :minPrice)
      and (:maxPrice is null or p.price <= :maxPrice)
    group by p.productId, p.name, p.description, p.price, p.discountPrice,p.thumbUrl, c.categoryId, c.name
    having (:minRating is null or coalesce(avg(r.rating), 0.0) >= :minRating)
       and (:minReviewCount is null or count(distinct r.reviewId) >= :minReviewCount)
    order by p.productId asc
    """)
    Page<ProductDiscoverRow> discoverDefault(
            @Param("q") String q,
            @Param("categoryId") Integer categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") Double minRating,
            @Param("minReviewCount") Long minReviewCount,
            @Param("since30") LocalDateTime since30,
            @Param("completedStatuses") List<String> completedStatuses,
            Pageable pageable
    );

    @Query("""
    select
      p.productId as productId,
      p.name as name,
      p.description as description,
      p.price as price,
      p.discountPrice as discountPrice,
      c.categoryId as categoryId,
      c.name as categoryName,
      coalesce(avg(r.rating), 0.0) as averageRating,
      count(distinct r.reviewId) as reviewCount,
      coalesce(sum(case
        when o.orderDate >= :since30 and lower(trim(coalesce(os.status,''))) in :completedStatuses
        then oi.quantity else 0 end), 0L) as unitsSoldLast30Days
    from Product p
      join p.category c
      left join p.reviews r
      left join p.orderItems oi
      left join oi.order o
      left join o.orderStatus os
    where coalesce(p.isActive, true) = true
      and coalesce(p.discontinued, false) = false
      and (
        :q is null
        or lower(p.name) like lower(concat('%', :q, '%'))
        or lower(cast(p.description as string)) like lower(concat('%', :q, '%'))
      )
      and (:categoryId is null or c.categoryId = :categoryId)
      and (:minPrice is null or p.price >= :minPrice)
      and (:maxPrice is null or p.price <= :maxPrice)
    group by p.productId, p.name, p.description, p.price, p.discountPrice, c.categoryId, c.name
    having (:minRating is null or coalesce(avg(r.rating), 0.0) >= :minRating)
       and (:minReviewCount is null or count(distinct r.reviewId) >= :minReviewCount)
    order by
      (
        (1.0 * coalesce(sum(case
          when o.orderDate >= :since30 and lower(trim(coalesce(os.status,''))) in :completedStatuses
          then oi.quantity else 0 end), 0L))
        + (coalesce(avg(r.rating), 0.0) * 10.0)
        + (count(distinct r.reviewId) * 0.1)
      ) desc,
      p.productId asc
    """)
    Page<ProductDiscoverRow> discoverTrending(
            @Param("q") String q,
            @Param("categoryId") Integer categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") Double minRating,
            @Param("minReviewCount") Long minReviewCount,
            @Param("since30") LocalDateTime since30,
            @Param("completedStatuses") List<String> completedStatuses,
            Pageable pageable
    );
}
