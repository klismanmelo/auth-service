package org.acme.auth.oauth.client;

import org.acme.auth.oauth.dto.GoogleUserInfo;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "google-userinfo-api")
@Path("/oauth2/v3/userinfo")
public interface GoogleUserInfoClient {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    GoogleUserInfo get(@HeaderParam("Authorization") String bearerToken);
}
