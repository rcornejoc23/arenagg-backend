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
@RequestMapping("/api/equipos")
@Tag(name = "Equipos")
public class EquipoController {

    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @Operation(summary = "Listar (publico)")
    @GetMapping
    public List<Equipo> getAll() {
        return equipoService.getAll();
    }

    @Operation(summary = "Obtener por id (publico)")
    @GetMapping("/{id}")
    public Equipo getById(@PathVariable Long id) {
        return equipoService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipo create(@Valid @RequestBody Equipo equipo) {
        return equipoService.create(equipo);
    }

    @Operation(summary = "Actualizar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Equipo update(@PathVariable Long id, @Valid @RequestBody Equipo equipo) {
        return equipoService.update(id, equipo);
    }

    @Operation(summary = "Eliminar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipoService.delete(id);
    }
}
