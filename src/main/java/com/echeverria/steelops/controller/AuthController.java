package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.LoginRequestDTO;
import com.echeverria.steelops.dto.response.AuthResponseDTO;
import com.echeverria.steelops.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "0. Autenticación JWT", description = "Login corporativo y consulta de sesión activa")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario y generar token JWT stateless")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener perfil y rol del usuario autenticado actual")
    public ResponseEntity<AuthResponseDTO> me(Authentication authentication) {
        return ResponseEntity.ok(authService.obtenerUsuarioActual(authentication.getName()));
    }
}
