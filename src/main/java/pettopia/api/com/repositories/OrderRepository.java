package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pettopia.api.com.entities.Order;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * Find order with all related data (customer, order items, products, status, discount)
     */
    @Query("""
        SELECT o FROM Order o
        LEFT JOIN FETCH o.customer c
        LEFT JOIN FETCH o.orderItems oi
        LEFT JOIN FETCH oi.product p
        LEFT JOIN FETCH o.orderStatus os
        LEFT JOIN FETCH o.discountCode dc
        WHERE o.orderId = :orderId
    """)
    Optional<Order> findByIdWithDetails(@Param("orderId") Integer orderId);
}

