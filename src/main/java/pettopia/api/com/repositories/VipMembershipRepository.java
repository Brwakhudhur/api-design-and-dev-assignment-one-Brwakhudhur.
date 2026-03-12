package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pettopia.api.com.entities.VipMembership;
import pettopia.api.com.enums.VipStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository for VIP membership data access.
 */
@Repository
public interface VipMembershipRepository extends JpaRepository<VipMembership, Long> {

    /**
     * Find VIP membership by customer ID.
     *
     * @param customerId the customer ID
     * @return Optional containing VipMembership if found
     */
    Optional<VipMembership> findByCustomerCustomerId(Long customerId);

    /**
     * Check if a customer has a VIP membership.
     *
     * @param customerId the customer ID
     * @return true if VIP membership exists, false otherwise
     */
    boolean existsByCustomerCustomerId(Long customerId);

    /**
     * Find all VIP memberships with a specific status.
     *
     * @param status the VIP status
     * @return list of VIP memberships
     */
    List<VipMembership> findByStatus(VipStatus status);
}
