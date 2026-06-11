package org.acme.auth.services;

import java.util.UUID;

import org.acme.auth.dto.AuthRequest;
import org.acme.auth.dto.AuthResponse;
import org.acme.auth.dto.LoginRequest;
import org.acme.auth.dto.LoginResponse;
import org.acme.auth.dto.RegisterRequest;
import org.acme.auth.dto.UserResponse;
import org.acme.auth.entity.User;
import org.acme.auth.model.enums.AgeCategory;
import org.acme.auth.model.enums.UserRole;
import org.acme.auth.repository.UserRepository;
import org.acme.auth.security.JwtService;
import org.acme.auth.util.AgeValidator;
import org.jboss.logging.Logger;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AuthService {

    private static final Logger logger = Logger.getLogger(AuthService.class);

    @Inject
    UserRepository userRepository;

    @Inject
    JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.emailExists(request.email.toLowerCase())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        AgeValidator.validateBirthDate(request.birthDate);

        int age = AgeValidator.calculateAge(request.birthDate);
        AgeCategory ageCategory = AgeValidator.categorizeAge(age);
        UserRole role = request.role != null ? request.role : UserRole.CLIENTE;

        logger.infof("Novo registro - %s (%s, %d anos)", request.email, ageCategory.name(), age);

        User user = new User();
        user.id = UUID.randomUUID();
        user.email = request.email.toLowerCase();
        user.username = request.username;
        user.password = BcryptUtil.bcryptHash(request.password);
        user.role = role;
        user.birthDate = request.birthDate;
        user.ageCategory = ageCategory;

        userRepository.persist(user);

        logger.infof("Usuário registrado: %s (id=%s)", user.email, user.id);

        return new UserResponse(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmailAndNotDeleted(request.email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Email ou senha inválidos"));

        if (user.password == null || !BcryptUtil.matches(request.password, user.password)) {
            throw new IllegalArgumentException("Email ou senha inválidos");
        }

        int currentAge = user.birthDate != null ? AgeValidator.calculateAge(user.birthDate) : 0;
        AgeCategory ageCategory = user.birthDate != null
                ? AgeValidator.categorizeAge(currentAge)
                : AgeCategory.ADULTO;

        String token = jwtService.generateToken(user.email, user.role, ageCategory, currentAge);
        String refreshToken = jwtService.generateRefreshToken(user.email);

        logger.infof("Login: %s (role=%s, age=%d)", user.email, user.role, currentAge);

        UserResponse userResponse = new UserResponse(user);
        return new LoginResponse(token, refreshToken, userResponse);
    }

    // Kept for OAuth compatibility
    @Transactional
    public AuthResponse register(AuthRequest request) {
        User user = new User();
        user.id = UUID.randomUUID();
        user.email = request.email;
        user.username = request.username;
        user.password = BcryptUtil.bcryptHash(request.password);
        userRepository.persist(user);
        String token = jwtService.generateToken(user.email);
        return new AuthResponse(user.id, user.email, user.username, token);
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!BcryptUtil.matches(request.password, user.password)) {
            throw new RuntimeException("Invalid password");
        }
        String token = jwtService.generateToken(user.email);
        return new AuthResponse(user.id, user.email, user.username, token);
    }
}
