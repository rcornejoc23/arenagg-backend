package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    boolean existsByJuegoId(Long juegoId);

    boolean existsBySedeId(Long sedeId);

    // Bloquea el torneo para que dos inscripciones simultaneas no superen los cupos
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Torneo t where t.id = :id")
    Optional<Torneo> buscarConBloqueo(Long id);
}
