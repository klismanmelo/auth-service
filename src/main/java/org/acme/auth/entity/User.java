package org.acme.auth.entity;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    public UUID id;

    @Column(unique = true, nullable = false)
    public String email;

    @Column(nullable = true)
    public String password;

    public String username;

    @Column(nullable = false)
    public String provider = "local";

    @Column(name = "external_id")
    public String externalId;
}
