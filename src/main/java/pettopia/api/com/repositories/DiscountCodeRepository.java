package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pettopia.api.com.entities.DiscountCode;

import java.util.Optional;

public interface DiscountCodeRepository extends JpaRepository<DiscountCode, Integer> {
    Optional<DiscountCode> findByCode(String code);
}

