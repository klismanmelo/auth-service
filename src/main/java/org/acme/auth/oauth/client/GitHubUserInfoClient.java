package org.acme.auth.oauth.client;

import org.acme.auth.oauth.dto.GitHubUserInfo;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "github-api")
@Path("/user")
public interface GitHubUserInfoClient {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    GitHubUserInfo get(@HeaderParam("Authorization") String bearerToken,
                       @HeaderParam("User-Agent")    String userAgent);
}
