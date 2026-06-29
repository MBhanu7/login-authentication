package com.bank.service;

import com.mybank.login.model.Customer;
import com.mybank.login.repository.CustomerRepository;
import com.mybank.login.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface AuthenticationService  {

    public String login(Long customerId, String password);
}
