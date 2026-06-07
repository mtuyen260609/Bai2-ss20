package com.example.bai2.controller;

import com.example.bai2.model.dto.AuthResponse;
import com.example.bai2.model.dto.LoginRequest;
import com.example.bai2.model.dto.RefreshTokenRequest;
import com.example.bai2.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gallery/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @RequestBody RefreshTokenRequest request
    ) {

        return ResponseEntity.ok(
                authService.refreshToken(
                        request.getRefreshToken()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            Authentication authentication
    ) {

        authService.logout(
                authentication.getName()
        );

        return ResponseEntity.ok(
                "Logout success"
        );
    }
}
