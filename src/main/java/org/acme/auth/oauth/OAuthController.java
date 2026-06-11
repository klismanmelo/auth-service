package org.acme.auth.oauth;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.acme.auth.dto.AuthResponse;
import org.acme.auth.oauth.dto.OAuthUrlResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth/oauth")
@Produces(MediaType.APPLICATION_JSON)
public class OAuthController {

    @Inject
    OAuthService oAuthService;

    @ConfigProperty(name = "oauth.frontend.callback-url")
    String frontendCallbackUrl;

    @GET
    @Path("/google/url")
    public OAuthUrlResponse googleAuthUrl() {
        return new OAuthUrlResponse(oAuthService.buildGoogleAuthUrl());
    }

    @GET
    @Path("/google/callback")
    public Response googleCallback(@QueryParam("code") String code) {
        AuthResponse auth = oAuthService.handleGoogleCallback(code);
        return Response.seeOther(buildRedirectUri(auth)).build();
    }

    @GET
    @Path("/github/url")
    public OAuthUrlResponse githubAuthUrl() {
        return new OAuthUrlResponse(oAuthService.buildGitHubAuthUrl());
    }

    @GET
    @Path("/github/callback")
    public Response githubCallback(@QueryParam("code") String code) {
        AuthResponse auth = oAuthService.handleGitHubCallback(code);
        return Response.seeOther(buildRedirectUri(auth)).build();
    }

    private URI buildRedirectUri(AuthResponse auth) {
        String url = frontendCallbackUrl
                + "?token=" + encode(auth.token)
                + "&id=" + encode(auth.id.toString())
                + "&email=" + encode(auth.email)
                + "&username=" + encode(auth.username);
        return URI.create(url);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
