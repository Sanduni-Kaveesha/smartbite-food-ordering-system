package com.smartbite.auth.service;

import com.smartbite.auth.dto.SignupRequest;
import com.smartbite.auth.entity.Role;
import com.smartbite.auth.entity.User;
import com.smartbite.auth.repository.RoleRepository;
import com.smartbite.auth.repository.UserRepository;
import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       CustomerRepository customerRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Customer registerCustomer(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail()) || customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("An account with this email address already exists.");
        }

        String username = request.getEmail().split("@")[0];
        int suffix = 1;
        String finalUsername = username;
        while (userRepository.existsByUsername(finalUsername)) {
            finalUsername = username + suffix++;
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(finalUsername, request.getEmail(), encodedPassword);
        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_CUSTOMER", "Registered Customer")));
        user.getRoles().add(customerRole);
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPassword(encodedPassword);
        customer.setPhoneNumber(request.getPhone());
        customer.setAddress(request.getAddress());

        return customerRepository.save(customer);
    }
}
