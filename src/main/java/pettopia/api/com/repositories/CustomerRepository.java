package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pettopia.api.com.entities.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
}

