package org.acme.auth.entity;

import org.acme.auth.model.enums.AgeCategory;
import org.acme.auth.model.enums.UserRole;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.persistence.Transient;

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

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    public UserRole role = UserRole.CLIENTE;

    @Column(name = "birth_date")
    public LocalDate birthDate;

    @Column(name = "age_category")
    @Enumerated(EnumType.STRING)
    public AgeCategory ageCategory;

    @Transient
    public Integer currentAge;

    public boolean isAdult() {
        return currentAge != null && currentAge >= 18;
    }

    public boolean isMinor() {
        return !isAdult();
    }
}
