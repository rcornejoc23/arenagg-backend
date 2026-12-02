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
@RequestMapping("/api/torneos")
@Tag(name = "Torneos")
public class TorneoController {

    private final TorneoService torneoService;

    public TorneoController(TorneoService torneoService) {
        this.torneoService = torneoService;
    }

    @Operation(summary = "Listar (publico)")
    @GetMapping
    public List<Torneo> getAll() {
        return torneoService.getAll();
    }

    @Operation(summary = "Obtener por id (publico)")
    @GetMapping("/{id}")
    public Torneo getById(@PathVariable Long id) {
        return torneoService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Torneo create(@Valid @RequestBody Torneo torneo) {
        return torneoService.create(torneo);
    }

    @Operation(summary = "Actualizar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Torneo update(@PathVariable Long id, @Valid @RequestBody Torneo torneo) {
        return torneoService.update(id, torneo);
    }

    @Operation(summary = "Eliminar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        torneoService.delete(id);
    }
}
