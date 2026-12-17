package com.unlearnarc.security.iam;

import java.util.List;

/** The verified facts about a Combine IAM account that UnlearnArc relies on. */
public record IamIdentity(String subject, String email, String name, String picture, List<String> roles) {

    public boolean isAdmin() {
        return roles.contains("ADMIN");
    }
}
