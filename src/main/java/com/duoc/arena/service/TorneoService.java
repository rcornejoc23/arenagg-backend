package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class TorneoService {

    private final TorneoRepository torneoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidaRepository partidaRepository;
    private final PatrocinadorRepository patrocinadorRepository;
    private final JuegoService juegoService;
    private final SedeService sedeService;

    public TorneoService(TorneoRepository torneoRepository, InscripcionRepository inscripcionRepository, PartidaRepository partidaRepository, PatrocinadorRepository patrocinadorRepository, JuegoService juegoService, SedeService sedeService) {
        this.torneoRepository = torneoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidaRepository = partidaRepository;
        this.patrocinadorRepository = patrocinadorRepository;
        this.juegoService = juegoService;
        this.sedeService = sedeService;
    }

    public List<Torneo> getAll() {
        return torneoRepository.findAll();
    }

    public Torneo getById(Long id) {
        return torneoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un torneo con id " + id));
    }

    public Torneo create(Torneo datos) {
        Torneo torneo = new Torneo();
        copiar(datos, torneo);
        return torneoRepository.save(torneo);
    }

    public Torneo update(Long id, Torneo datos) {
        Torneo existente = getById(id);
        long ocupados = inscripcionRepository.countByTorneoIdAndEstadoNot(id, EstadoInscripcion.RECHAZADA);
        if (datos.getCupos() < ocupados) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ocupados + " equipos ya estan inscritos: no se pueden dejar menos cupos");
        }
        copiar(datos, existente);
        return torneoRepository.save(existente);
    }

    public void delete(Long id) {
        Torneo torneo = getById(id);
        if (inscripcionRepository.existsByTorneoId(id) || partidaRepository.existsByTorneoId(id)
                || patrocinadorRepository.existsByTorneoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el torneo tiene inscripciones, partidas o patrocinadores");
        }
        torneoRepository.delete(torneo);
    }

    private void copiar(Torneo datos, Torneo torneo) {
        if (datos.getFechaFin().isBefore(datos.getFechaInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de termino no puede ser anterior a la de inicio");
        }
        if (datos.getJuego() == null || datos.getJuego().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el juego: \"juego\": {\"id\": 1}");
        }
        if (datos.getSede() == null || datos.getSede().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar la sede: \"sede\": {\"id\": 1}");
        }
        torneo.setJuego(juegoService.getById(datos.getJuego().getId()));
        torneo.setSede(sedeService.getById(datos.getSede().getId()));
        torneo.setNombre(datos.getNombre().trim());
        torneo.setFechaInicio(datos.getFechaInicio());
        torneo.setFechaFin(datos.getFechaFin());
        torneo.setCupos(datos.getCupos());
        torneo.setPremio(datos.getPremio());
        torneo.setEstado(datos.getEstado());
    }
}
