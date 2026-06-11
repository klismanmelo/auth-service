package org.acme.auth.security;

import org.acme.auth.model.enums.AgeCategory;
import org.acme.auth.model.enums.UserRole;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.util.Set;

@ApplicationScoped
public class JwtService {

    public String generateToken(String email) {
        return Jwt.subject(email)
                .issuer("quarkus-jwt")
                .groups(Set.of("user"))
                .expiresIn(Duration.ofHours(24))
                .sign();
    }

    public String generateToken(String email, UserRole role, AgeCategory ageCategory, int currentAge) {
        return Jwt.subject(email)
                .issuer("quarkus-jwt")
                .groups(Set.of(role.name().toLowerCase()))
                .claim("role", role.name())
                .claim("age_category", ageCategory.name())
                .claim("current_age", currentAge)
                .expiresIn(Duration.ofHours(24))
                .sign();
    }

    public String generateRefreshToken(String email) {
        return Jwt.subject(email)
                .issuer("quarkus-jwt")
                .claim("type", "refresh")
                .expiresIn(Duration.ofDays(30))
                .sign();
    }
}
