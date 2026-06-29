package com.bank.controller;

import com.mybank.login.dto.AccountDetailsDto;
import com.mybank.login.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication API for login and related operations")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;

    @RestController
    public class AuthenticationController {

        @Autowired
        private AuthenticationService authenticationService;

        @PostMapping("/login")
        @Operation(
                summary = "User login",
                description = "Authenticate user with customerId and password. Returns token, expiration, and account details.",
                responses = {
                        @ApiResponse(responseCode = "200", description = "Successful login",
                                content = @Content(mediaType = "application/json")),
                        @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials",
                                content = @Content(mediaType = "application/json"))
                }
        )
        public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
            try {
                Map<String, Object> response = authenticationService.loginWithDetails(
                        loginRequest.getCustomerId(),
                        loginRequest.getPassword()
                );
                return ResponseEntity.ok(response);

            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", e.getMessage()));
            }
        }

}
