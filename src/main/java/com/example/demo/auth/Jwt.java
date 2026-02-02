package com.example.demo.auth;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import com.example.demo.users.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class Jwt {
    private final Claims claims;
    private final SecretKey secretKey;

    public Jwt(Claims claims, SecretKey secretKey) {
        this.claims = claims;
        this.secretKey = secretKey;
    }
    
    public boolean isExpired() {
        return claims.getExpiration().before(new Date());
    }
    
    public UUID getUserId() {
        return UUID.fromString(claims.getSubject());
    }
    
    public Role getUserRole() {
        return Role.valueOf(claims.get("role", String.class));
    }
    
    public String toString() {
        return Jwts.builder().claims(claims).signWith(secretKey).compact();
    }
}
