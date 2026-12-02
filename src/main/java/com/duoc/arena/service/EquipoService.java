package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidaRepository partidaRepository;

    public EquipoService(EquipoRepository equipoRepository, JugadorRepository jugadorRepository, InscripcionRepository inscripcionRepository, PartidaRepository partidaRepository) {
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidaRepository = partidaRepository;
    }

    public List<Equipo> getAll() {
        return equipoRepository.findAll();
    }

    public Equipo getById(Long id) {
        return equipoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un equipo con id " + id));
    }

    public Equipo create(Equipo datos) {
        Equipo equipo = new Equipo();
        copiar(datos, equipo);
        return equipoRepository.save(equipo);
    }

    public Equipo update(Long id, Equipo datos) {
        Equipo existente = getById(id);
        copiar(datos, existente);
        return equipoRepository.save(existente);
    }

    public void delete(Long id) {
        Equipo equipo = getById(id);
        if (jugadorRepository.existsByEquipoId(id) || inscripcionRepository.existsByEquipoId(id)
                || partidaRepository.existsByEquipoAIdOrEquipoBId(id, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el equipo tiene jugadores, inscripciones o partidas");
        }
        equipoRepository.delete(equipo);
    }

    private void copiar(Equipo datos, Equipo equipo) {
        String nombre = datos.getNombre().trim();
        String tag = datos.getTag().trim().toUpperCase(Locale.ROOT);
        equipoRepository.findByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (!otro.getId().equals(equipo.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese nombre");
            }
        });
        equipoRepository.findByTag(tag).ifPresent(otro -> {
            if (!otro.getId().equals(equipo.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese tag");
            }
        });
        equipo.setNombre(nombre);
        equipo.setTag(tag);
        equipo.setPais(datos.getPais().trim());
    }
}
