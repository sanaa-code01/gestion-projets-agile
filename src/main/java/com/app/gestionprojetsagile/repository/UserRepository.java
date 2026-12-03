package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    List<User> findByRoleAndAvailableTrue(Role role);

    default User getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
