package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.AuthResponse;
import com.inmuebles.inmuebles_api.dto.LoginRequest;
import com.inmuebles.inmuebles_api.dto.RegisterRequest;
import com.inmuebles.inmuebles_api.exception.EmailAlreadyExistsException;
import com.inmuebles.inmuebles_api.exception.InvalidCredentialsException;
import com.inmuebles.inmuebles_api.model.User;
import com.inmuebles.inmuebles_api.repository.UserRepository;
import com.inmuebles.inmuebles_api.security.CustomUserDetails;
import com.inmuebles.inmuebles_api.security.JwtService;
import com.inmuebles.inmuebles_api.security.TokenRevocationService;
import com.inmuebles.inmuebles_api.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email()
                .trim()
                .toLowerCase();

        final org.springframework.security.core.Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException();
        }

        var user = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getUsername()
        );
    }

    @Override
    public void logout(String token) {
        tokenRevocationService.revokeToken(token);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email()
                .trim()
                .toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException();
        }

        User user = User.builder()
                .fullName(request.fullName()
                        .trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail()
        );
    }
}
