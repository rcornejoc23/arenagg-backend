package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByTorneoId(Long torneoId);

    boolean existsByEquipoId(Long equipoId);

    Optional<Inscripcion> findByTorneoIdAndEquipoId(Long torneoId, Long equipoId);

    // Cupos ocupados: las inscripciones rechazadas no cuentan
    long countByTorneoIdAndEstadoNot(Long torneoId, EstadoInscripcion estado);
}
