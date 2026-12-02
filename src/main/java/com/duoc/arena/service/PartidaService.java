package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final TorneoService torneoService;
    private final EquipoService equipoService;

    public PartidaService(PartidaRepository partidaRepository, InscripcionRepository inscripcionRepository, TorneoService torneoService, EquipoService equipoService) {
        this.partidaRepository = partidaRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.torneoService = torneoService;
        this.equipoService = equipoService;
    }

    public List<Partida> getAll() {
        return partidaRepository.findAll();
    }

    public Partida getById(Long id) {
        return partidaRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una partida con id " + id));
    }

    public Partida create(Partida datos) {
        Partida partida = new Partida();
        copiar(datos, partida);
        return partidaRepository.save(partida);
    }

    public Partida update(Long id, Partida datos) {
        Partida existente = getById(id);
        copiar(datos, existente);
        return partidaRepository.save(existente);
    }

    public void delete(Long id) {
        partidaRepository.delete(getById(id));
    }

    private void copiar(Partida datos, Partida partida) {
        if (datos.getTorneo() == null || datos.getTorneo().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el torneo: \"torneo\": {\"id\": 1}");
        }
        if (datos.getEquipoA() == null || datos.getEquipoA().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el equipo A: \"equipoA\": {\"id\": 1}");
        }
        if (datos.getEquipoB() == null || datos.getEquipoB().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el equipo B: \"equipoB\": {\"id\": 1}");
        }
        if (datos.getEquipoA().getId().equals(datos.getEquipoB().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un equipo no puede jugar contra si mismo");
        }
        Torneo torneo = torneoService.getById(datos.getTorneo().getId());
        Equipo equipoA = equipoService.getById(datos.getEquipoA().getId());
        Equipo equipoB = equipoService.getById(datos.getEquipoB().getId());
        validarInscrito(torneo, equipoA);
        validarInscrito(torneo, equipoB);
        partida.setTorneo(torneo);
        partida.setEquipoA(equipoA);
        partida.setEquipoB(equipoB);
        partida.setRonda(datos.getRonda().trim());
        partida.setFecha(datos.getFecha());
        partida.setPuntajeA(datos.getPuntajeA());
        partida.setPuntajeB(datos.getPuntajeB());
    }

    // Solo juegan equipos con inscripcion pendiente o confirmada en ese torneo
    private void validarInscrito(Torneo torneo, Equipo equipo) {
        boolean inscrito = inscripcionRepository.findByTorneoIdAndEquipoId(torneo.getId(), equipo.getId())
                .filter(i -> i.getEstado() != EstadoInscripcion.RECHAZADA).isPresent();
        if (!inscrito) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, equipo.getNombre() + " no esta inscrito en " + torneo.getNombre());
        }
    }
}
