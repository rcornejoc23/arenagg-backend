package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    Optional<Jugador> findByNicknameIgnoreCase(String nickname);

    boolean existsByEquipoId(Long equipoId);
}
