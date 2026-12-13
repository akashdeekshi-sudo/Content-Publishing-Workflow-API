package com.Content_Publishing_Workflow_API.service;

import com.Content_Publishing_Workflow_API.dto.AuthResponse;
import com.Content_Publishing_Workflow_API.dto.LoginRequest;
import com.Content_Publishing_Workflow_API.dto.RegisterRequest;
import com.Content_Publishing_Workflow_API.exception.ConflictException;
import com.Content_Publishing_Workflow_API.exception.NotFoundException;
import com.Content_Publishing_Workflow_API.model.User;
import com.Content_Publishing_Workflow_API.repository.UserRepository;
import com.Content_Publishing_Workflow_API.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository users,
            PasswordEncoder encoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (users.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Email already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(encoder.encode(request.password()));
        user.setRole(request.role());
        user = users.save(user);

        UserDetails principal = org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles(user.getRole().name())
            .build();

        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = users.findByEmail(authentication.getName())
            .orElseThrow(() -> new NotFoundException("User not found"));

        String token = jwtService.generateToken((UserDetails) authentication.getPrincipal());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
