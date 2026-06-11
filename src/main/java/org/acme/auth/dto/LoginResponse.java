package org.acme.auth.dto;

public class LoginResponse {

    public String token;
    public String refreshToken;
    public UserResponse user;

    public LoginResponse(String token, String refreshToken, UserResponse user) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
    }
}
