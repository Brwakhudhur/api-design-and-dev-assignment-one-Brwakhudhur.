package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pettopia.api.com.entities.Product;

import java.util.List;

/**
 * @deprecated Legacy stock-risk query path.
 * Use ProductRepository#findInventoryPressure(...) through InventoryPressureService instead,
 * which is now the canonical source for risk calculation and ordering.
 */
@Deprecated(forRemoval = false, since = "2026-03")
public interface StockRiskRepository extends JpaRepository<Product, Integer> {

    /**
     * @deprecated Replaced by InventoryPressureService pipeline.
     */
    @Deprecated(forRemoval = false, since = "2026-03")
    @Query(value = """
        SELECT 
            p.product_id,
            p.name,
            COALESCE(p.stock_quantity, 0) as stock_quantity,
            COALESCE(SUM(CASE 
                WHEN o.order_date >= DATE_SUB(NOW(), INTERVAL 7 DAY) THEN oi.quantity 
                ELSE 0 
            END), 0) AS units_sold_last_7_days,
            CASE 
                WHEN COALESCE(SUM(CASE 
                    WHEN o.order_date >= DATE_SUB(NOW(), INTERVAL 7 DAY) THEN oi.quantity 
                    ELSE 0 
                END), 0) = 0 THEN NULL
                ELSE COALESCE(p.stock_quantity, 0) / 
                     (COALESCE(SUM(CASE 
                        WHEN o.order_date >= DATE_SUB(NOW(), INTERVAL 7 DAY) THEN oi.quantity 
                        ELSE 0 
                     END), 0) / 7.0)
            END AS days_of_cover,
            CASE 
                WHEN COALESCE(p.stock_quantity, 0) < 10 THEN 'high'
                WHEN COALESCE(p.stock_quantity, 0) < 30 THEN 'medium'
                ELSE 'low'
            END AS risk_label
        FROM products p
        LEFT JOIN order_items oi ON p.product_id = oi.product_id
        LEFT JOIN orders o ON oi.order_id = o.order_id
        WHERE COALESCE(p.is_active, 1) = 1 AND COALESCE(p.discontinued, 0) = 0
        GROUP BY p.product_id, p.name, p.stock_quantity
        ORDER BY 
            CASE WHEN COALESCE(p.stock_quantity, 0) < 10 THEN 0
                 WHEN COALESCE(p.stock_quantity, 0) < 30 THEN 1
                 ELSE 2 END,
            days_of_cover ASC
        """, nativeQuery = true)
    List<Object[]> findStockAtRiskRaw();
}
