package org.acme.auth.dto;

import org.acme.auth.entity.User;
import org.acme.auth.model.enums.AgeCategory;
import org.acme.auth.model.enums.UserRole;
import org.acme.auth.util.AgeValidator;
import java.util.UUID;

public class UserResponse {

    public UUID id;
    public String name;
    public String email;
    public UserRole role;
    public AgeCategory ageCategory;
    public Integer currentAge;

    public UserResponse(User user) {
        this.id = user.id;
        this.name = user.username;
        this.email = user.email;
        this.role = user.role;
        this.ageCategory = user.ageCategory;
        this.currentAge = user.birthDate != null ? AgeValidator.calculateAge(user.birthDate) : null;
    }
}
