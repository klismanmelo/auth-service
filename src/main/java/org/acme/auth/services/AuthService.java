package org.acme.auth.services;

import java.util.UUID;

import org.acme.auth.dto.AuthRequest;
import org.acme.auth.dto.AuthResponse;
import org.acme.auth.entity.User;
import org.acme.auth.repository.UserRepository;
import org.acme.auth.security.JwtService;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AuthService {

    @Inject
    UserRepository userRepository;

    @Inject
    JwtService jwtService;

    @Transactional
    public AuthResponse register(AuthRequest request) {

        User user = new User();

        user.id = UUID.randomUUID();

        user.email = request.email;
        user.username = request.username;

        // HASH DA SENHA
        user.password = BcryptUtil.bcryptHash(request.password);

        userRepository.persist(user);

        String token = jwtService.generateToken(user.email);

        return new AuthResponse(
                user.id,
                user.email,
                user.username,
                token);
    }

    public AuthResponse login(AuthRequest request) {

        User user = userRepository.findByEmail(request.email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // VERIFICA HASH
        boolean passwordMatch = BcryptUtil.matches(
                request.password,
                user.password);

        if (!passwordMatch) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(user.email);

        return new AuthResponse(
                user.id,
                user.email,
                user.username,
                token);
    }
}