package com.duoc.arena.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "partida")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "torneo_id", nullable = false)
    private Torneo torneo;

    @ManyToOne
    @JoinColumn(name = "equipo_a_id", nullable = false)
    private Equipo equipoA;

    @ManyToOne
    @JoinColumn(name = "equipo_b_id", nullable = false)
    private Equipo equipoB;

    @NotBlank(message = "La ronda es obligatoria")
    @Size(max = 30)
    private String ronda;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDateTime fecha;

    // Vacios mientras la partida no se juega
    @PositiveOrZero(message = "El puntaje no puede ser negativo")
    private Integer puntajeA;

    @PositiveOrZero(message = "El puntaje no puede ser negativo")
    private Integer puntajeB;

    public Partida() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Torneo getTorneo() { return torneo; }
    public void setTorneo(Torneo torneo) { this.torneo = torneo; }

    public Equipo getEquipoA() { return equipoA; }
    public void setEquipoA(Equipo equipoA) { this.equipoA = equipoA; }

    public Equipo getEquipoB() { return equipoB; }
    public void setEquipoB(Equipo equipoB) { this.equipoB = equipoB; }

    public String getRonda() { return ronda; }
    public void setRonda(String ronda) { this.ronda = ronda; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public Integer getPuntajeA() { return puntajeA; }
    public void setPuntajeA(Integer puntajeA) { this.puntajeA = puntajeA; }

    public Integer getPuntajeB() { return puntajeB; }
    public void setPuntajeB(Integer puntajeB) { this.puntajeB = puntajeB; }

    // Nombre del ganador calculado con los puntajes (no se guarda en la tabla)
    public String getGanador() {
        if (puntajeA == null || puntajeB == null || puntajeA.equals(puntajeB)) {
            return null;
        }
        return puntajeA > puntajeB ? equipoA.getNombre() : equipoB.getNombre();
    }
}
