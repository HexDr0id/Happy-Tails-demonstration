package com.happytails.springserver.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class JwtService {
    @Value("${secret.key}")
    private String SECRET_KEY;
    @Value("${secret.lifetime}")
    private long VALIDITY;

    public String generateToken(UserDetails userDetails) {
        Instant instant = Instant.now();
        return Jwts
                .builder()
                .subject(userDetails.getUsername())
                .issuedAt(Date.from(instant))
                .expiration(Date
                        .from(instant
                                .plusMillis(TimeUnit
                                        .MINUTES
                                        .toMillis(VALIDITY)
                                )))
                .signWith(generateKey())
                .compact();
    }

    public String extractUsername(String jwt) {
        return getClaims(jwt).getSubject();
    }

    private Claims getClaims(String jwt) {
        return Jwts
                .parser()
                .verifyWith(generateKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    public boolean isTokenValid(String jwt) {
        return getClaims(jwt).getExpiration().after(Date.from(Instant.now()));
    }

    private SecretKey generateKey() {
        byte[] decodedKey = Base64.getDecoder().decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(decodedKey);
    }
}
