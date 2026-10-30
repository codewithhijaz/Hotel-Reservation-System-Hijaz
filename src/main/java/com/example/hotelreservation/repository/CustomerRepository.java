package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findFirstByEmailIgnoreCase(String email);
}

