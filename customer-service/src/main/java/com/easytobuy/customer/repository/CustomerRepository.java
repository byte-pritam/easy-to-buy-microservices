package com.easytobuy.customer.repository;

import com.easytobuy.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    public boolean existsByEmail(String email);
}
