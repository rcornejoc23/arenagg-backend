package com.duoc.arena.service;

import java.time.LocalDate;
import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final TorneoRepository torneoRepository;
    private final PartidaRepository partidaRepository;
    private final EquipoService equipoService;

    public InscripcionService(InscripcionRepository inscripcionRepository, TorneoRepository torneoRepository, PartidaRepository partidaRepository, EquipoService equipoService) {
        this.inscripcionRepository = inscripcionRepository;
        this.torneoRepository = torneoRepository;
        this.partidaRepository = partidaRepository;
        this.equipoService = equipoService;
    }

    public List<Inscripcion> getAll() {
        return inscripcionRepository.findAll();
    }

    public Inscripcion getById(Long id) {
        return inscripcionRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una inscripcion con id " + id));
    }

    // @Transactional mantiene el bloqueo del torneo hasta guardar la inscripcion
    @Transactional
    public Inscripcion create(Inscripcion datos) {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setFecha(LocalDate.now());
        copiar(datos, inscripcion);
        return inscripcionRepository.save(inscripcion);
    }

    @Transactional
    public Inscripcion update(Long id, Inscripcion datos) {
        Inscripcion existente = getById(id);
        copiar(datos, existente);
        return inscripcionRepository.save(existente);
    }

    public void delete(Long id) {
        Inscripcion inscripcion = getById(id);
        if (partidaRepository.equipoJuegaEnTorneo(inscripcion.getTorneo().getId(), inscripcion.getEquipo().getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el equipo ya tiene partidas en este torneo");
        }
        inscripcionRepository.delete(inscripcion);
    }

    private void copiar(Inscripcion datos, Inscripcion inscripcion) {
        if (datos.getTorneo() == null || datos.getTorneo().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el torneo: \"torneo\": {\"id\": 1}");
        }
        if (datos.getEquipo() == null || datos.getEquipo().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el equipo: \"equipo\": {\"id\": 1}");
        }
        Long torneoId = datos.getTorneo().getId();
        Torneo torneo = torneoRepository.buscarConBloqueo(torneoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un torneo con id " + torneoId));
        Equipo equipo = equipoService.getById(datos.getEquipo().getId());
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El torneo ya finalizo");
        }
        inscripcionRepository.findByTorneoIdAndEquipoId(torneo.getId(), equipo.getId()).ifPresent(otra -> {
            if (!otra.getId().equals(inscripcion.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El equipo ya esta inscrito en este torneo");
            }
        });
        // Si la inscripcion ya ocupaba un cupo de este torneo, no se cuenta dos veces
        boolean yaOcupaba = inscripcion.getId() != null && inscripcion.getEstado() != EstadoInscripcion.RECHAZADA
                && inscripcion.getTorneo().getId().equals(torneo.getId());
        long ocupados = inscripcionRepository.countByTorneoIdAndEstadoNot(torneo.getId(), EstadoInscripcion.RECHAZADA);
        if (datos.getEstado() != EstadoInscripcion.RECHAZADA && !yaOcupaba && ocupados >= torneo.getCupos()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El torneo no tiene cupos disponibles");
        }
        inscripcion.setTorneo(torneo);
        inscripcion.setEquipo(equipo);
        inscripcion.setEstado(datos.getEstado());
    }
}
