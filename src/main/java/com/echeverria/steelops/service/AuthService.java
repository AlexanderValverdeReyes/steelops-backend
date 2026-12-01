package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.LoginRequestDTO;
import com.echeverria.steelops.dto.response.AuthResponseDTO;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO request);
    AuthResponseDTO obtenerUsuarioActual(String username);
}
