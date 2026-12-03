package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.LoginRequest;
import com.app.gestionprojetsagile.dto.request.RegisterRequest;
import com.app.gestionprojetsagile.dto.response.AuthResponse;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.exception.DuplicateResourceException;
import com.app.gestionprojetsagile.mapper.UserMapper;
import com.app.gestionprojetsagile.repository.UserRepository;
import com.app.gestionprojetsagile.security.JwtService;
import com.app.gestionprojetsagile.security.SecurityUser;
import com.app.gestionprojetsagile.service.facade.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Nom d'utilisateur déjà utilisé : " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email déjà utilisé : " + request.email());
        }
        User user = new User(request.username(), request.email(),
                passwordEncoder.encode(request.password()), request.fullName(), request.role());
        if (request.skills() != null) {
            request.skills().forEach(s -> user.getSkills().add(s.trim().toLowerCase()));
        }
        User saved = userRepository.save(user);
        return tokenFor(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Throws BadCredentialsException (-> 401) if the credentials are wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = userRepository.findByUsername(request.username()).orElseThrow();
        return tokenFor(user);
    }

    private AuthResponse tokenFor(User user) {
        String token = jwtService.generateToken(new SecurityUser(user));
        return AuthResponse.bearer(token, jwtService.getExpirationMinutes(), userMapper.toResponse(user));
    }
}
