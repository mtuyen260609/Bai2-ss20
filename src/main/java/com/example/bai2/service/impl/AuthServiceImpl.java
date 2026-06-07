package com.example.bai2.service.impl;

import com.example.bai2.model.dto.AuthResponse;
import com.example.bai2.model.dto.LoginRequest;
import com.example.bai2.model.entity.Account;
import com.example.bai2.model.entity.TokenSession;
import com.example.bai2.repository.AccountRepository;
import com.example.bai2.repository.TokenSessionRepository;
import com.example.bai2.security.JwtService;
import com.example.bai2.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl
        implements AuthService {

    private final AccountRepository accountRepository;

    private final TokenSessionRepository tokenSessionRepository;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse login(
            LoginRequest request
    ) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Account account =
                accountRepository
                        .findByUsername(
                                request.getUsername()
                        )
                        .orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(
                        account
                );

        String refreshToken =
                jwtService.generateRefreshToken(
                        account
                );

        TokenSession session =
                TokenSession.builder()
                        .refreshTokenValue(
                                refreshToken
                        )
                        .expired(false)
                        .revoked(false)
                        .account(account)
                        .build();

        tokenSessionRepository.save(session);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public AuthResponse refreshToken(
            String refreshToken
    ) {

        TokenSession session =
                tokenSessionRepository
                        .findByRefreshTokenValue(
                                refreshToken
                        )
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Refresh token invalid"
                                )
                        );

        if (session.isExpired()
                || session.isRevoked()) {

            throw new RuntimeException(
                    "Refresh token revoked"
            );
        }

        String username =
                jwtService.extractUsername(
                        refreshToken
                );

        Account account =
                accountRepository
                        .findByUsername(username)
                        .orElseThrow();

        String newAccessToken =
                jwtService.generateAccessToken(
                        account
                );

        return AuthResponse.builder()
                .accessToken(
                        newAccessToken
                )
                .refreshToken(
                        refreshToken
                )
                .build();
    }

    @Override
    public void logout(
            String username
    ) {

        Account account =
                accountRepository
                        .findByUsername(
                                username
                        )
                        .orElseThrow();

        List<TokenSession> sessions =
                tokenSessionRepository
                        .findAllByAccountIdAndExpiredFalseAndRevokedFalse(
                                account.getId()
                        );

        sessions.forEach(session -> {
                    session.setExpired(true);
                    session.setRevoked(true);
                });

        tokenSessionRepository.saveAll(
                sessions
        );

        SecurityContextHolder.clearContext();
    }
}