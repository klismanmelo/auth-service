package org.acme.auth.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

import org.acme.auth.entity.User;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public Optional<User> findByExternalId(String provider, String externalId) {
        return find("provider = ?1 and externalId = ?2", provider, externalId).firstResultOptional();
    }
}
