package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.Role;

import java.util.Set;

public record UserResponse(Long id, String username, String email, String fullName, Role role,
                           Set<String> skills, boolean available, int maxActiveTasks) {
}
