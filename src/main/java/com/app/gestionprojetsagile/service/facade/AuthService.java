package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.LoginRequest;
import com.app.gestionprojetsagile.dto.request.RegisterRequest;
import com.app.gestionprojetsagile.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
