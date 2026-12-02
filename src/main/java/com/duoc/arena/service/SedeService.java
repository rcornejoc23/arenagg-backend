package com.duoc.arena.service;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class SedeService {

    private final SedeRepository sedeRepository;
    private final TorneoRepository torneoRepository;

    public SedeService(SedeRepository sedeRepository, TorneoRepository torneoRepository) {
        this.sedeRepository = sedeRepository;
        this.torneoRepository = torneoRepository;
    }

    public List<Sede> getAll() {
        return sedeRepository.findAll();
    }

    public Sede getById(Long id) {
        return sedeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una sede con id " + id));
    }

    public Sede create(Sede datos) {
        Sede sede = new Sede();
        copiar(datos, sede);
        return sedeRepository.save(sede);
    }

    public Sede update(Long id, Sede datos) {
        Sede existente = getById(id);
        copiar(datos, existente);
        return sedeRepository.save(existente);
    }

    public void delete(Long id) {
        Sede sede = getById(id);
        if (torneoRepository.existsBySedeId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: la sede tiene torneos");
        }
        sedeRepository.delete(sede);
    }

    private void copiar(Sede datos, Sede sede) {
        String nombre = datos.getNombre().trim();
        sedeRepository.findByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (!otro.getId().equals(sede.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una sede con ese nombre");
            }
        });
        sede.setNombre(nombre);
        sede.setCiudad(datos.getCiudad().trim());
        sede.setCapacidad(datos.getCapacidad());
    }
}
