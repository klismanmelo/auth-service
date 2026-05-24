package org.acme.auth.entity;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    public UUID id;

    @Column(unique = true)
    public String email;

    public String password;

    public String username;
}
