package org.acme.auth.security;

import java.time.Duration;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtService {
    public String generateToken(String email) {

        return Jwt.subject(email)
                .issuer("quarkus-jwt")
                .groups(Set.of("user"))
                .expiresIn(Duration.ofHours(24))
                .sign();
    }
}
