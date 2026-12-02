package com.duoc.arena.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "patrocinador")
public class Patrocinador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    private String nombre;

    // Aporte en pesos chilenos
    @NotNull(message = "El aporte es obligatorio")
    @PositiveOrZero(message = "El aporte no puede ser negativo")
    @Max(value = 1000000000, message = "El aporte es demasiado alto")
    private Long aporte;

    @ManyToOne
    @JoinColumn(name = "torneo_id", nullable = false)
    private Torneo torneo;

    public Patrocinador() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getAporte() { return aporte; }
    public void setAporte(Long aporte) { this.aporte = aporte; }

    public Torneo getTorneo() { return torneo; }
    public void setTorneo(Torneo torneo) { this.torneo = torneo; }
}
