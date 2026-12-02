package com.smartbite.customer.repository;

import com.smartbite.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findFirstByEmailOrderByIdAsc(String email);
    Optional<Customer> findByUserId(Long userId);
    Optional<Customer> findFirstByUserIdOrderByIdAsc(Long userId);
    Optional<Customer> findByUserUsername(String username);
    Optional<Customer> findFirstByUserUsernameOrderByIdAsc(String username);
    Optional<Customer> findByUserEmail(String email);
    Optional<Customer> findFirstByUserEmailOrderByIdAsc(String email);
    boolean existsByEmail(String email);
}
