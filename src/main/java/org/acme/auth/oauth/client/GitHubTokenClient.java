package org.acme.auth.oauth.client;

import org.acme.auth.oauth.dto.GitHubTokenResponse;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "github-token-api")
@Path("/login/oauth/access_token")
public interface GitHubTokenClient {

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    GitHubTokenResponse exchange(
            @FormParam("code")          String code,
            @FormParam("client_id")     String clientId,
            @FormParam("client_secret") String clientSecret,
            @FormParam("redirect_uri")  String redirectUri
    );
}
