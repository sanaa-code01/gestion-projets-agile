package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.UserProfileUpdateRequest;
import com.app.gestionprojetsagile.dto.response.UserResponse;
import com.app.gestionprojetsagile.enums.Role;

import java.util.List;

public interface UserService {

    UserResponse getMyProfile();

    UserResponse updateMyProfile(UserProfileUpdateRequest request);

    UserResponse findById(Long id);

    /** @param role optional filter */
    List<UserResponse> findAll(Role role);
}
