package org.acme.auth.oauth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubTokenResponse {

    @JsonProperty("access_token")
    public String accessToken;

    @JsonProperty("token_type")
    public String tokenType;

    public String scope;
}
