package com.example.bai2.security;

import com.example.bai2.model.entity.Account;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(
                secretKey.getBytes()
        );
    }

    public String generateAccessToken(
            Account account
    ) {

        Map<String, Object> claims =
                new HashMap<>();

        List<String> roles =
                account.getRoles()
                        .stream()
                        .map(role ->
                                role.getRoleName()
                        )
                        .toList();

        claims.put(
                "roles",
                roles
        );

        return createToken(
                claims,
                account.getUsername(),
                1000L * 60 * 15
        );
    }

    public String generateRefreshToken(
            Account account
    ) {

        return createToken(
                new HashMap<>(),
                account.getUsername(),
                1000L * 60 * 60 * 24 * 7
        );
    }

    private String createToken(
            Map<String, Object> claims,
            String username,
            long expiration
    ) {

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(
                        new Date()
                )
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + expiration
                        )
                )
                .signWith(
                        getSignKey(),
                        SignatureAlgorithm.HS256
                )
                .compact();
    }

    public String extractUsername(
            String token
    ) {

        return extractClaim(
                token,
                Claims::getSubject
        );
    }

    public <T> T extractClaim(
            String token,
            Function<Claims, T> resolver
    ) {

        Claims claims =
                extractAllClaims(token);

        return resolver.apply(claims);
    }

    private Claims extractAllClaims(
            String token
    ) {

        return Jwts.parserBuilder()
                .setSigningKey(
                        getSignKey()
                )
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isTokenValid(
            String token,
            String username
    ) {

        return username.equals(
                extractUsername(token)
        ) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(
            String token
    ) {

        return extractClaim(
                token,
                Claims::getExpiration
        ).before(new Date());
    }
}
