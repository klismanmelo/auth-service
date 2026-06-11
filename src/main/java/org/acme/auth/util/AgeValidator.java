package org.acme.auth.util;

import org.acme.auth.model.enums.AgeCategory;
import java.time.LocalDate;
import java.time.Period;

public class AgeValidator {

    public static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date cannot be null");
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public static AgeCategory categorizeAge(int age) {
        if (age < 13) return AgeCategory.CRIANCA;
        if (age < 18) return AgeCategory.ADOLESCENTE;
        if (age < 65) return AgeCategory.ADULTO;
        return AgeCategory.SENIOR;
    }

    public static AgeCategory categorizeAge(LocalDate birthDate) {
        return categorizeAge(calculateAge(birthDate));
    }

    public static void validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Data de nascimento é obrigatória");
        }
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser no futuro");
        }
        if (calculateAge(birthDate) > 150) {
            throw new IllegalArgumentException("Data de nascimento inválida");
        }
    }

    public static boolean isAdult(LocalDate birthDate) {
        return calculateAge(birthDate) >= 18;
    }

    public static boolean isMinor(LocalDate birthDate) {
        return !isAdult(birthDate);
    }

    public static String getAgeDescription(LocalDate birthDate) {
        int age = calculateAge(birthDate);
        return categorizeAge(age).name() + " (" + age + " anos)";
    }
}
