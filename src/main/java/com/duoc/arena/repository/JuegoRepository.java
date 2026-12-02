package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JuegoRepository extends JpaRepository<Juego, Long> {

    Optional<Juego> findByNombreIgnoreCase(String nombre);
}
