package io.github.silvelle.filebox.auth.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 256) String email,
        @NotBlank @Size(min = 15, max = 128) String password,
        @Size(min = 1, max = 80) String displayName
) {
    public RegisterRequest {
        if (email != null) {
            email = email.strip();
        }
        if (displayName != null) {
            displayName = displayName.strip();
        }
    }
}
