package com.smartbite.customer.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Optional<Customer> findByEmail(String emailOrUsername) {
        if (emailOrUsername == null || emailOrUsername.isBlank()) {
            return Optional.empty();
        }
        // First try finding by associated user's username
        Optional<Customer> customer = customerRepository.findFirstByUserUsernameOrderByIdAsc(emailOrUsername);
        if (customer.isPresent()) {
            return customer;
        }
        // Then try finding by associated user's email
        customer = customerRepository.findFirstByUserEmailOrderByIdAsc(emailOrUsername);
        if (customer.isPresent()) {
            return customer;
        }
        // Fallback to customer's direct email
        return customerRepository.findFirstByEmailOrderByIdAsc(emailOrUsername);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    @Transactional
    public Customer updateProfile(Long customerId, String name, String phone, String address, Double lat, Double lng) {
        Customer customer = getCustomerById(customerId);
        customer.setName(name);
        customer.setPhoneNumber(phone);
        customer.setAddress(address);
        customer.setLatitude(lat);
        customer.setLongitude(lng);
        return customerRepository.save(customer);
    }
}
