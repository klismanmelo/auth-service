package org.acme.auth.oauth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GoogleTokenResponse {

    @JsonProperty("access_token")
    public String accessToken;

    @JsonProperty("id_token")
    public String idToken;

    @JsonProperty("expires_in")
    public int expiresIn;

    @JsonProperty("token_type")
    public String tokenType;
}
