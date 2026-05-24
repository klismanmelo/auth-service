package org.acme.auth.dto;

import java.util.UUID;

public class AuthResponse {
    public UUID id;
    public String email;
    public String username;
    public String token;

    public AuthResponse(UUID id, String email, String username, String token) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.token = token;
    }
}
