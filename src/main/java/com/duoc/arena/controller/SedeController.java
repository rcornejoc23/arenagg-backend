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
@RequestMapping("/api/sedes")
@Tag(name = "Sedes")
public class SedeController {

    private final SedeService sedeService;

    public SedeController(SedeService sedeService) {
        this.sedeService = sedeService;
    }

    @Operation(summary = "Listar (publico)")
    @GetMapping
    public List<Sede> getAll() {
        return sedeService.getAll();
    }

    @Operation(summary = "Obtener por id (publico)")
    @GetMapping("/{id}")
    public Sede getById(@PathVariable Long id) {
        return sedeService.getById(id);
    }

    @Operation(summary = "Crear (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sede create(@Valid @RequestBody Sede sede) {
        return sedeService.create(sede);
    }

    @Operation(summary = "Actualizar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Sede update(@PathVariable Long id, @Valid @RequestBody Sede sede) {
        return sedeService.update(id, sede);
    }

    @Operation(summary = "Eliminar (ADMIN u ORGANIZADOR)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sedeService.delete(id);
    }
}
