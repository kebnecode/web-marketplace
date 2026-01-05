package com.marketplace.web3.controller;

import com.marketplace.web3.dto.JwtResponse;
import com.marketplace.web3.dto.LoginRequest;
import com.marketplace.web3.dto.RegisterRequest;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.entity.UserRole;
import com.marketplace.web3.security.JwtUtils;
import com.marketplace.web3.service.CustomUserDetailsService;
import com.marketplace.web3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    CustomUserDetailsService userDetailsService;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            Optional<User> userOptional = userService.findByUsername(loginRequest.getUsername());
            if (!userOptional.isPresent()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "User not found");
                return ResponseEntity.badRequest().body(error);
            }
            
            User userDetails = userOptional.get();

            return ResponseEntity.ok(new JwtResponse(
                    jwt,
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail(),
                    userDetails.getRole().toString()));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid credentials");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest signUpRequest) {
        // Check if username exists
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error: Username is already taken!");
            return ResponseEntity.badRequest().body(error);
        }

        // Check if email exists
        if (userService.existsByEmail(signUpRequest.getEmail())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error: Email is already in use!");
            return ResponseEntity.badRequest().body(error);
        }

        // Create new user's account
        User user = userService.createUser(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                signUpRequest.getPassword(),
                signUpRequest.getFirstName(),
                signUpRequest.getLastName());

        if (signUpRequest.getWalletAddress() != null && !signUpRequest.getWalletAddress().isEmpty()) {
            user.setWalletAddress(signUpRequest.getWalletAddress());
            user = userService.findByEmail(signUpRequest.getEmail()).map(u -> {
                u.setWalletAddress(signUpRequest.getWalletAddress());
                return u;
            }).orElse(user);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signup-vendor")
    public ResponseEntity<?> registerVendor(@RequestBody RegisterRequest signUpRequest) {
        // Check if username exists
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error: Username is already taken!");
            return ResponseEntity.badRequest().body(error);
        }

        // Check if email exists
        if (userService.existsByEmail(signUpRequest.getEmail())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error: Email is already in use!");
            return ResponseEntity.badRequest().body(error);
        }

        // Create new vendor's account
        User user = userService.createVendor(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                signUpRequest.getPassword(),
                signUpRequest.getFirstName(),
                signUpRequest.getLastName());

        if (signUpRequest.getWalletAddress() != null && !signUpRequest.getWalletAddress().isEmpty()) {
            user.setWalletAddress(signUpRequest.getWalletAddress());
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Vendor registered successfully!");
        return ResponseEntity.ok(response);
    }
}