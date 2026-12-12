package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.AuthResponse;
import com.inmuebles.inmuebles_api.dto.LoginRequest;
import com.inmuebles.inmuebles_api.dto.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    void logout(String token);
    AuthResponse register(RegisterRequest request);
}
