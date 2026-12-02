package com.duoc.arena.controller;

import com.duoc.arena.dto.*;
import com.duoc.arena.entity.*;
import com.duoc.arena.service.*;
import com.duoc.arena.security.JwtService;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion")
public class AuthController {

    private static final String COOKIE = "refreshToken";

    private final AuthService authService;
    private final JwtService jwtService;
    private final boolean cookieSecure;

    public AuthController(AuthService authService, JwtService jwtService,
                          @Value("${jwt.cookie-secure}") boolean cookieSecure) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.cookieSecure = cookieSecure;
    }

    @Operation(summary = "Iniciar sesion")
    @PostMapping("/login")
    public ResponseEntity<SesionResponse> login(@Valid @RequestBody LoginRequest datos) {
        return responder(authService.login(datos));
    }

    @Operation(summary = "Renovar el token usando la cookie")
    @PostMapping("/refresh")
    public ResponseEntity<SesionResponse> refresh(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        return responder(authService.renovar(refreshToken));
    }

    @Operation(summary = "Cerrar sesion")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO)).build();
    }

    @Operation(summary = "Usuario autenticado")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public Usuario me(@Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario) {
        return usuario;
    }

    // El access token va en el body y el refresh en una cookie que JavaScript no puede leer
    private ResponseEntity<SesionResponse> responder(Usuario usuario) {
        String refresh = cookie(jwtService.crearRefresh(usuario), jwtService.getDuracionRefresh());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refresh)
                .body(new SesionResponse(jwtService.crearAccess(usuario), usuario));
    }

    private String cookie(String valor, Duration duracion) {
        return ResponseCookie.from(COOKIE, valor).httpOnly(true).secure(cookieSecure)
                .sameSite("Strict").path("/api/auth").maxAge(duracion).build().toString();
    }
}
