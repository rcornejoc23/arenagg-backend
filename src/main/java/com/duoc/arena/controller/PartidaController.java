package com.duoc.arena.controller;

import com.duoc.arena.entity.*;
import com.duoc.arena.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partidas")
@Tag(name = "Partidas")
public class PartidaController {

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @Operation(summary = "Listar (publico)")
    @GetMapping
    public List<Partida> getAll() {
        return partidaService.getAll();
    }

    @Operation(summary = "Obtener por id (publico)")
    @GetMapping("/{id}")
    public Partida getById(@PathVariable Long id) {
        return partidaService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Partida create(@Valid @RequestBody Partida partida) {
        return partidaService.create(partida);
    }

    @Operation(summary = "Actualizar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Partida update(@PathVariable Long id, @Valid @RequestBody Partida partida) {
        return partidaService.update(id, partida);
    }

    @Operation(summary = "Eliminar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        partidaService.delete(id);
    }
}
