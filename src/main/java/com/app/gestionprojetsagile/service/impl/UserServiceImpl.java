package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.UserProfileUpdateRequest;
import com.app.gestionprojetsagile.dto.response.UserResponse;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.mapper.UserMapper;
import com.app.gestionprojetsagile.repository.UserRepository;
import com.app.gestionprojetsagile.security.CurrentUserProvider;
import com.app.gestionprojetsagile.service.facade.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final UserMapper userMapper;

    @Override
    public UserResponse getMyProfile() {
        return userMapper.toResponse(currentUserProvider.getCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(UserProfileUpdateRequest request) {
        User user = currentUserProvider.getCurrentUser();
        if (request.fullName() != null) {
            user.setFullName(request.fullName());
        }
        if (request.skills() != null) {
            user.getSkills().clear();
            request.skills().forEach(s -> user.getSkills().add(s.trim().toLowerCase()));
        }
        if (request.available() != null) {
            user.setAvailable(request.available());
        }
        if (request.maxActiveTasks() != null) {
            user.setMaxActiveTasks(request.maxActiveTasks());
        }
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse findById(Long id) {
        return userMapper.toResponse(userRepository.getOrThrow(id));
    }

    @Override
    public List<UserResponse> findAll(Role role) {
        List<User> users = role == null ? userRepository.findAll() : userRepository.findByRole(role);
        return users.stream().map(userMapper::toResponse).toList();
    }
}
