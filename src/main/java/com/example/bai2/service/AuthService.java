package com.example.bai2.service;


import com.example.bai2.model.dto.AuthResponse;
import com.example.bai2.model.dto.LoginRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);

    void logout(String username);
}
