package com.duoc.arena.service;

import com.duoc.arena.dto.LoginRequest;
import com.duoc.arena.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Usuario login(LoginRequest datos) {
        // Mismo mensaje en ambos casos para no revelar que correos existen
        return usuarioRepository.findByCorreo(datos.getCorreo().trim().toLowerCase(Locale.ROOT))
                .filter(u -> passwordEncoder.matches(datos.getPassword(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contrasena incorrectos"));
    }

    public Usuario renovar(String refreshToken) {
        return jwtService.validar(refreshToken, JwtService.REFRESH).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesion no es valida o expiro"));
    }

    // Aumentar la version invalida todos los tokens del usuario
    @Transactional
    public void logout(String refreshToken) {
        jwtService.validar(refreshToken, JwtService.REFRESH).ifPresent(u -> {
            u.setVersionToken(u.getVersionToken() + 1);
            usuarioRepository.save(u);
        });
    }
}
