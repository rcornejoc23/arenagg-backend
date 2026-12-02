package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    boolean existsByTorneoId(Long torneoId);

    boolean existsByEquipoAIdOrEquipoBId(Long equipoAId, Long equipoBId);

    @Query("select count(p) > 0 from Partida p where p.torneo.id = :torneoId and (p.equipoA.id = :equipoId or p.equipoB.id = :equipoId)")
    boolean equipoJuegaEnTorneo(Long torneoId, Long equipoId);
}
