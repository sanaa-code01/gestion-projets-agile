package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.UserProfileUpdateRequest;
import com.app.gestionprojetsagile.dto.response.UserResponse;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.service.facade.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Utilisateurs")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me() {
        return userService.getMyProfile();
    }

    /** Skills and availability, used for task assignment. */
    @PutMapping("/me")
    public UserResponse updateMe(@Valid @RequestBody UserProfileUpdateRequest request) {
        return userService.updateMyProfile(request);
    }

    @GetMapping
    public List<UserResponse> findAll(@RequestParam(required = false) Role role) {
        return userService.findAll(role);
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }
}
