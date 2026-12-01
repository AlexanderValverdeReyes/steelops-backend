package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.LoginRequestDTO;
import com.echeverria.steelops.dto.response.AuthResponseDTO;
import com.echeverria.steelops.exception.ResourceNotFoundException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.Usuario;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.UsuarioRepository;
import com.echeverria.steelops.security.CustomUserDetailsService;
import com.echeverria.steelops.security.JwtService;
import com.echeverria.steelops.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO login(LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + request.getUsername()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getUsername());
        String rolNombre = usuario.getRol().getNombre().name();
        String token = jwtService.generateToken(userDetails, rolNombre, usuario.getNombreCompleto());

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(usuario.getUsername())
                .modulo("AUTH")
                .accion("INICIO_SESION")
                .detalle("Inicio de sesión exitoso con rol " + rolNombre + " (" + usuario.getNombreCompleto() + ")")
                .fechaHora(LocalDateTime.now())
                .build());

        return AuthResponseDTO.builder()
                .token(token)
                .username(usuario.getUsername())
                .nombreCompleto(usuario.getNombreCompleto())
                .cargo(usuario.getCargo())
                .rol(rolNombre)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO obtenerUsuarioActual(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado: " + username));

        return AuthResponseDTO.builder()
                .username(usuario.getUsername())
                .nombreCompleto(usuario.getNombreCompleto())
                .cargo(usuario.getCargo())
                .rol(usuario.getRol().getNombre().name())
                .build();
    }
}
