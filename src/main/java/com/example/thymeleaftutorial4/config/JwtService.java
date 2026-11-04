package com.example.thymeleaftutorial4.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    // Extract username from the JWT subject.
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract a specific claim.
    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimResolver
    ) {
        Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    // Generate JWT with default claims.
    public String generateToken(String username) {
        return generateToken(username, new HashMap<>());
    }

    // Generate JWT with additional claims.
    public String generateToken(
            String username,
            Map<String, Object> claims
    ) {
        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + 1000L * 60 * 60 * 24
        );

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignInKey())
                .compact();
    }

    // Validate username and token expiration.
    public boolean isTokenValid(String username, String token) {
        String extractedUsername = extractUsername(token);

        return username.equals(extractedUsername)
                && !isTokenExpired(token);
    }

    // Check whether the JWT has expired.
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Extract expiration date.
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Verify JWT signature and extract claims.
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Decode Base64 secret and construct signing key.
    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}