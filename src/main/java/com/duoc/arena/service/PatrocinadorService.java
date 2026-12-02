package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PatrocinadorService {

    private final PatrocinadorRepository patrocinadorRepository;
    private final TorneoService torneoService;

    public PatrocinadorService(PatrocinadorRepository patrocinadorRepository, TorneoService torneoService) {
        this.patrocinadorRepository = patrocinadorRepository;
        this.torneoService = torneoService;
    }

    public List<Patrocinador> getAll() {
        return patrocinadorRepository.findAll();
    }

    public Patrocinador getById(Long id) {
        return patrocinadorRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un patrocinador con id " + id));
    }

    public Patrocinador create(Patrocinador datos) {
        Patrocinador patrocinador = new Patrocinador();
        copiar(datos, patrocinador);
        return patrocinadorRepository.save(patrocinador);
    }

    public Patrocinador update(Long id, Patrocinador datos) {
        Patrocinador existente = getById(id);
        copiar(datos, existente);
        return patrocinadorRepository.save(existente);
    }

    public void delete(Long id) {
        patrocinadorRepository.delete(getById(id));
    }

    private void copiar(Patrocinador datos, Patrocinador patrocinador) {
        if (datos.getTorneo() == null || datos.getTorneo().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el torneo: \"torneo\": {\"id\": 1}");
        }
        patrocinador.setTorneo(torneoService.getById(datos.getTorneo().getId()));
        patrocinador.setNombre(datos.getNombre().trim());
        patrocinador.setAporte(datos.getAporte());
    }
}
