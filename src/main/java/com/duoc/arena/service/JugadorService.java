package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class JugadorService {

    private final JugadorRepository jugadorRepository;
    private final EquipoService equipoService;

    public JugadorService(JugadorRepository jugadorRepository, EquipoService equipoService) {
        this.jugadorRepository = jugadorRepository;
        this.equipoService = equipoService;
    }

    public List<Jugador> getAll() {
        return jugadorRepository.findAll();
    }

    public Jugador getById(Long id) {
        return jugadorRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un jugador con id " + id));
    }

    public Jugador create(Jugador datos) {
        Jugador jugador = new Jugador();
        copiar(datos, jugador);
        return jugadorRepository.save(jugador);
    }

    public Jugador update(Long id, Jugador datos) {
        Jugador existente = getById(id);
        copiar(datos, existente);
        return jugadorRepository.save(existente);
    }

    public void delete(Long id) {
        jugadorRepository.delete(getById(id));
    }

    private void copiar(Jugador datos, Jugador jugador) {
        String nickname = datos.getNickname().trim();
        jugadorRepository.findByNicknameIgnoreCase(nickname).ifPresent(otro -> {
            if (!otro.getId().equals(jugador.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un jugador con ese nickname");
            }
        });
        jugador.setNickname(nickname);
        jugador.setNombre(datos.getNombre().trim());
        jugador.setRol(datos.getRol().trim());
        jugador.setEdad(datos.getEdad());
        // El equipo es opcional: sin equipo el jugador queda como agente libre
        boolean sinEquipo = datos.getEquipo() == null || datos.getEquipo().getId() == null;
        jugador.setEquipo(sinEquipo ? null : equipoService.getById(datos.getEquipo().getId()));
    }
}
