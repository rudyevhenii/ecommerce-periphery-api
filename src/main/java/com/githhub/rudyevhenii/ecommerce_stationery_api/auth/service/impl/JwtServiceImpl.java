package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.impl;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.JwtService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.InvalidJwtTokenException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.JwtTokenExpirationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtServiceImpl implements JwtService {

    private static final String ROLES = "roles";

    @Value("${security.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Value("${security.jwt.secret-key}")
    private String secretToken;

    @Override
    public String generateAccessToken(UserDetails userDetails) {
        return generateToken(userDetails, accessTokenExpiration);
    }

    @Override
    public String generateRefreshToken(UserDetails userDetails) {
        return generateToken(userDetails, refreshTokenExpiration);
    }

    @Override
    public String extractEmail(String token) {
        return extractClaims(Claims::getSubject, token);
    }

    @Override
    public boolean isTokenValid(String token, UserDetails userDetails) {
        return !isTokenExpired(token) && userDetails.getUsername().equals(extractEmail(token));
    }

    private String generateToken(UserDetails userDetails, long expiration) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim(ROLES, userDetails.getAuthorities())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plus(expiration, ChronoUnit.MILLIS)))
                .signWith(signWithSecretKey())
                .compact();
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(Claims::getIssuedAt, token)
                .after(Date.from(Instant.now()));
    }

    private <T> T extractClaims(Function<Claims, T> claimsFunc, String token) {
        Claims payload;
        try {
            payload = Jwts.parser()
                    .verifyWith(signWithSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new JwtTokenExpirationException("Jwt token has expired");
        } catch (JwtException e) {
            throw new InvalidJwtTokenException("Invalid Jwt token");
        }

        return claimsFunc.apply(payload);
    }

    private SecretKey signWithSecretKey() {
        byte[] keyBytes = secretToken.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
