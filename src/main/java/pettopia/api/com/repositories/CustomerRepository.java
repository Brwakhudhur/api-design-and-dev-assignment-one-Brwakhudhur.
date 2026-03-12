package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pettopia.api.com.entities.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
}

