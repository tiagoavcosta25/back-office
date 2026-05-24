package com.costat.backoffice.common;

import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

    public String hash(String rawPassword) {
        // TODO: Replace with PasswordEncoder with Spring security
        return rawPassword;
    }

    public boolean matches(String givenPassword, String passwordHash) {
        return passwordHash.equals(hash(givenPassword));
    }
}
