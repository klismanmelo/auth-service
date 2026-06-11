package org.acme.auth.oauth.client;

import org.acme.auth.oauth.dto.GoogleTokenResponse;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "google-token-api")
@Path("/token")
public interface GoogleTokenClient {

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    GoogleTokenResponse exchange(
            @FormParam("code")          String code,
            @FormParam("client_id")     String clientId,
            @FormParam("client_secret") String clientSecret,
            @FormParam("redirect_uri")  String redirectUri,
            @FormParam("grant_type")    String grantType
    );
}
