package com.bank.service;

import com.mybank.login.dto.AccountDetailsDto;
import com.mybank.login.model.Customer;
import com.mybank.login.repository.CustomerRepository;
import com.bank.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PostAuthorize;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RestTemplate restTemplate;

    private final String ACCOUNT_SERVICE_URL = "http://localhost:8080/accounts/details";

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Map<String, Object> loginWithDetails(Long customerId, String password) throws Exception {
        if (!jwtUtil.isValidPassword(password)) {
            throw new Exception("Password does not meet security requirements.");
        }

        String sanitizedPassword = jwtUtil.sanitize(password);
        Optional<Customer> customerOptional = customerRepository.findByCustomerId(customerId);

        if (customerOptional.isPresent()) {
            Customer customer = customerOptional.get();
            if (!passwordEncoder.matches(sanitizedPassword, customer.getPassword())) {
                throw new Exception("Invalid password");
            }
        } else {
            throw new Exception("Customer not found");
        }

        String token = jwtUtil.generateToken(String.valueOf(customerId));
        AccountDetailsDto accountDetails = getAccountDetails(customerId);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("expiresInMillis", jwtUtil.getExpirationTime());
        response.put("accountDetails", accountDetails);

        return response;
    }

    private AccountDetailsDto getAccountDetails(Long customerId) throws Exception {
        try {
            String url = ACCOUNT_SERVICE_URL + customerId;

            AccountDetailsDto accountDetails = restTemplate.getForObject(url, AccountDetailsDto.class);

            if (accountDetails == null) {
                throw new Exception("Account details not found");
            }

            return accountDetails;

        } catch (HttpClientErrorException.NotFound e) {
            throw new Exception("Account details not found");
        } catch (Exception e) {
            throw new Exception("Failed to fetch account details: " + e.getMessage());
        }
    }
}
