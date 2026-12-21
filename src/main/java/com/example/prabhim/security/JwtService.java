package com.example.prabhim.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.prabhim.entity.User;
import com.example.prabhim.repository.SessionRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final Key key;
    private final SessionRepository sessionRepository;

    private final long accessTokenValidity;
    private final long refreshTokenValidity;

    public JwtService(
            @Value("${jwt.secret:}") String secret,
            @Value("${jwt.access-token-validity-ms:86400000}") long accessTokenValidity,
            @Value("${jwt.refresh-token-validity-ms:2592000000}") long refreshTokenValidity,
            SessionRepository sessionRepository) {
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET is not configured! Generating an ephemeral HS256 signing key. "
                    + "All existing tokens will return 401 Unauthorized after every server restart. "
                    + "Set a persistent JWT_SECRET (at least 32 characters) in .env or environment variables.");
            this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < 32) {
                log.warn("JWT_SECRET is shorter than 32 bytes; deriving a 256-bit key via SHA-256. "
                        + "Consider configuring a random 32+ character secret.");
                try {
                    keyBytes = MessageDigest.getInstance("SHA-256").digest(keyBytes);
                } catch (NoSuchAlgorithmException e) {
                    throw new IllegalStateException("SHA-256 algorithm unavailable", e);
                }
            }
            this.key = Keys.hmacShaKeyFor(keyBytes);
        }
        this.accessTokenValidity = accessTokenValidity > 0 ? accessTokenValidity : 24 * 60 * 60 * 1000L;
        this.refreshTokenValidity = refreshTokenValidity > 0 ? refreshTokenValidity : 30L * 24 * 60 * 60 * 1000L;
        this.sessionRepository = sessionRepository;
    }

    public String generateAccessToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("type", "access")
                .claim("email", user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("type", "refresh")
                .claim("email", user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateAccessToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody();
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody();
            return "refresh".equals(claims.get("type", String.class)) && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String generateAccessTokenFromRefresh(String refreshToken) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(refreshToken).getBody();
        UUID userId = UUID.fromString(claims.getSubject());
        String email = claims.get("email", String.class);
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("type", "access")
                .claim("email", email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String rotateRefreshToken(String oldRefreshToken) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(oldRefreshToken).getBody();
        UUID userId = UUID.fromString(claims.getSubject());
        String email = claims.get("email", String.class);
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("type", "refresh")
                .claim("email", email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public void invalidateRefreshToken(String refreshToken) {
        sessionRepository.deleteByRefreshToken(refreshToken);
    }

    public UUID extractUserId(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        String subject = claims.getSubject();
        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Token subject is not a valid UUID: " + subject);
        }
    }

    public String extractEmail(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        return claims.get("email", String.class);
    }
}
