package org.acme.auth.oauth;

import java.util.UUID;

import org.acme.auth.dto.AuthResponse;
import org.acme.auth.entity.User;
import org.acme.auth.oauth.client.GitHubTokenClient;
import org.acme.auth.oauth.client.GitHubUserInfoClient;
import org.acme.auth.oauth.client.GoogleTokenClient;
import org.acme.auth.oauth.client.GoogleUserInfoClient;
import org.acme.auth.oauth.dto.GitHubUserInfo;
import org.acme.auth.oauth.dto.GoogleTokenResponse;
import org.acme.auth.oauth.dto.GoogleUserInfo;
import org.acme.auth.repository.UserRepository;
import org.acme.auth.security.JwtService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class OAuthService {

    @Inject
    @RestClient
    GoogleTokenClient googleTokenClient;

    @Inject
    @RestClient
    GoogleUserInfoClient googleUserInfoClient;

    @Inject
    @RestClient
    GitHubTokenClient gitHubTokenClient;

    @Inject
    @RestClient
    GitHubUserInfoClient gitHubUserInfoClient;

    @Inject
    UserRepository userRepository;

    @Inject
    JwtService jwtService;

    @ConfigProperty(name = "oauth.google.client-id")
    String googleClientId;

    @ConfigProperty(name = "oauth.google.client-secret")
    String googleClientSecret;

    @ConfigProperty(name = "oauth.google.redirect-uri")
    String googleRedirectUri;

    @ConfigProperty(name = "oauth.github.client-id")
    String githubClientId;

    @ConfigProperty(name = "oauth.github.client-secret")
    String githubClientSecret;

    @ConfigProperty(name = "oauth.github.redirect-uri")
    String githubRedirectUri;

    public String buildGoogleAuthUrl() {
        return "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + googleClientId
                + "&redirect_uri=" + googleRedirectUri
                + "&response_type=code"
                + "&scope=openid%20email%20profile"
                + "&access_type=offline";
    }

    public String buildGitHubAuthUrl() {
        return "https://github.com/login/oauth/authorize"
                + "?client_id=" + githubClientId
                + "&redirect_uri=" + githubRedirectUri
                + "&scope=user:email";
    }

    @Transactional
    public AuthResponse handleGoogleCallback(String code) {
        GoogleTokenResponse tokens = googleTokenClient.exchange(
                code,
                googleClientId,
                googleClientSecret,
                googleRedirectUri,
                "authorization_code"
        );

        GoogleUserInfo userInfo = googleUserInfoClient.get("Bearer " + tokens.accessToken);

        if (!userInfo.emailVerified) {
            throw new BadRequestException("Google email not verified");
        }

        User user = userRepository.findByExternalId("google", userInfo.sub)
                .orElseGet(() -> createSocialUser(userInfo.email, userInfo.name, "google", userInfo.sub));

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse handleGitHubCallback(String code) {
        var tokens = gitHubTokenClient.exchange(
                code,
                githubClientId,
                githubClientSecret,
                githubRedirectUri
        );

        GitHubUserInfo userInfo = gitHubUserInfoClient.get(
                "Bearer " + tokens.accessToken,
                "auth-service"
        );

        if (userInfo.email == null || userInfo.email.isBlank()) {
            throw new BadRequestException("GitHub account has no public email. Enable a public email in your GitHub settings.");
        }

        User user = userRepository.findByExternalId("github", String.valueOf(userInfo.id))
                .orElseGet(() -> createSocialUser(userInfo.email, userInfo.name != null ? userInfo.name : userInfo.login, "github", String.valueOf(userInfo.id)));

        return buildAuthResponse(user);
    }

    // Garante que o mesmo email não seja duplicado entre providers
    private User createSocialUser(String email, String name, String provider, String externalId) {
        userRepository.findByEmail(email).ifPresent(existing -> {
            throw new BadRequestException(
                    "Email " + email + " already registered via '" + existing.provider + "'. Use that provider to login.");
        });

        User user = new User();
        user.id = UUID.randomUUID();
        user.email = email;
        user.username = name;
        user.provider = provider;
        user.externalId = externalId;

        userRepository.persist(user);
        return user;
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.email);
        return new AuthResponse(user.id, user.email, user.username, token);
    }
}
