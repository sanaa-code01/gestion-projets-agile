package com.app.gestionprojetsagile.security;

import com.app.gestionprojetsagile.entity.User;

/**
 * Gives services the authenticated user without coupling them to Spring Security
 * (Dependency Inversion: easy to mock in unit tests).
 */
public interface CurrentUserProvider {

    User getCurrentUser();
}
