package com.duoc.arena.repository;

import com.duoc.arena.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatrocinadorRepository extends JpaRepository<Patrocinador, Long> {

    boolean existsByTorneoId(Long torneoId);
}
