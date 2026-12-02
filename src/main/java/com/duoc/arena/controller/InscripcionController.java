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
@RequestMapping("/api/inscripciones")
@Tag(name = "Inscripciones")
public class InscripcionController {

    private final InscripcionService inscripcionService;

    public InscripcionController(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    @Operation(summary = "Listar (publico)")
    @GetMapping
    public List<Inscripcion> getAll() {
        return inscripcionService.getAll();
    }

    @Operation(summary = "Obtener por id (publico)")
    @GetMapping("/{id}")
    public Inscripcion getById(@PathVariable Long id) {
        return inscripcionService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inscripcion create(@Valid @RequestBody Inscripcion inscripcion) {
        return inscripcionService.create(inscripcion);
    }

    @Operation(summary = "Actualizar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Inscripcion update(@PathVariable Long id, @Valid @RequestBody Inscripcion inscripcion) {
        return inscripcionService.update(id, inscripcion);
    }

    @Operation(summary = "Eliminar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        inscripcionService.delete(id);
    }
}
