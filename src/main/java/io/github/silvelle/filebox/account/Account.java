package io.github.silvelle.filebox.account;


public record Account(
        String id, String displayName, String email, String passwordHash) {
}
