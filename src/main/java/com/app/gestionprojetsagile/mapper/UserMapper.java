package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.UserResponse;
import com.app.gestionprojetsagile.entity.User;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(),
                user.getRole(), Set.copyOf(user.getSkills()), user.isAvailable(), user.getMaxActiveTasks());
    }
}
