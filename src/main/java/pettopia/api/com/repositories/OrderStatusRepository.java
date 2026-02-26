package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pettopia.api.com.entities.OrderStatus;

import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Integer> {
    Optional<OrderStatus> findByStatusIgnoreCase(String status);
}

