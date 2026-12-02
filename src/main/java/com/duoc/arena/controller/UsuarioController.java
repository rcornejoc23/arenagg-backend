package com.duoc.arena.controller;

import com.duoc.arena.entity.*;
import com.duoc.arena.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<Usuario> getAll() {
        return usuarioService.getAll();
    }

    @Operation(summary = "Obtener por id (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public Usuario getById(@PathVariable Long id) {
        return usuarioService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario create(@Valid @RequestBody Usuario usuario) {
        return usuarioService.create(usuario);
    }

    @Operation(summary = "Actualizar (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Usuario update(@PathVariable Long id, @Valid @RequestBody Usuario usuario,
                          @Parameter(hidden = true) @AuthenticationPrincipal Usuario admin) {
        return usuarioService.update(id, usuario, admin);
    }

    @Operation(summary = "Eliminar (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal Usuario admin) {
        usuarioService.delete(id, admin);
    }
}
