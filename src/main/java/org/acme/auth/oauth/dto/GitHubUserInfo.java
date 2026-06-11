package org.acme.auth.oauth.dto;

public class GitHubUserInfo {

    public long id;
    public String login;
    public String email;
    public String name;

    @com.fasterxml.jackson.annotation.JsonProperty("avatar_url")
    public String avatarUrl;
}
