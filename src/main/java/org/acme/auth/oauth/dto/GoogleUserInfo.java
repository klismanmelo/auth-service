package org.acme.auth.oauth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GoogleUserInfo {

    public String sub;
    public String email;
    public String name;
    public String picture;

    @JsonProperty("email_verified")
    public boolean emailVerified;
}
