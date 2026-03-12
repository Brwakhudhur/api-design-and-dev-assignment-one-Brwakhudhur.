package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pettopia.api.com.entities.DiscountCode;

import java.util.Optional;

/**
 * Repository for DiscountCode entity
 */
@Repository
public interface DiscountCodeRepository extends JpaRepository<DiscountCode, Integer> {

    /**
     * Find discount code by code string
     */
    Optional<DiscountCode> findByCode(String code);

    /**
     * Check if code exists (case-insensitive)
     */
    boolean existsByCodeIgnoreCase(String code);
}

