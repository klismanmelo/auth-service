package org.acme.auth.controllers;

import org.acme.auth.dto.AuthRequest;
import org.acme.auth.dto.AuthResponse;
import org.acme.auth.entity.User;
import org.acme.auth.repository.UserRepository;
import org.acme.auth.services.AuthService;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthController {
    @Inject
    AuthService authService;

    @Inject
    UserRepository userRepository;

    @Inject
    JsonWebToken jwt;

    @POST
    @Path("/register")
    public AuthResponse register(AuthRequest request) {

        return authService.register(request);
    }

    @POST
    @Path("/login")
    public AuthResponse login(AuthRequest request) {
        return authService.login(request);
    }

    @GET
    @Path("/me")
    @RolesAllowed("user")
    public User getCurrentUser() {

        String email = jwt.getSubject();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}