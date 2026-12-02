package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class JuegoService {

    private final JuegoRepository juegoRepository;
    private final TorneoRepository torneoRepository;

    public JuegoService(JuegoRepository juegoRepository, TorneoRepository torneoRepository) {
        this.juegoRepository = juegoRepository;
        this.torneoRepository = torneoRepository;
    }

    public List<Juego> getAll() {
        return juegoRepository.findAll();
    }

    public Juego getById(Long id) {
        return juegoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un juego con id " + id));
    }

    public Juego create(Juego datos) {
        Juego juego = new Juego();
        copiar(datos, juego);
        return juegoRepository.save(juego);
    }

    public Juego update(Long id, Juego datos) {
        Juego existente = getById(id);
        copiar(datos, existente);
        return juegoRepository.save(existente);
    }

    public void delete(Long id) {
        Juego juego = getById(id);
        if (torneoRepository.existsByJuegoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el juego tiene torneos");
        }
        juegoRepository.delete(juego);
    }

    private void copiar(Juego datos, Juego juego) {
        String nombre = datos.getNombre().trim();
        juegoRepository.findByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (!otro.getId().equals(juego.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un juego con ese nombre");
            }
        });
        juego.setNombre(nombre);
        juego.setGenero(datos.getGenero().trim());
        juego.setPlataforma(datos.getPlataforma().trim());
    }
}
