package com.app.gestionprojetsagile.dto.request;

import com.app.gestionprojetsagile.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères") String password,
        @Size(max = 100) String fullName,
        @NotNull Role role,
        Set<String> skills) {
}
