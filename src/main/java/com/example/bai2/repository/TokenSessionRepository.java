package com.example.bai2.repository;

import com.example.bai2.model.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {

    Optional<TokenSession>
    findByRefreshTokenValue(
            String refreshToken
    );

    List<TokenSession>
    findAllByAccountIdAndExpiredFalseAndRevokedFalse(
            Long accountId
    );
}
