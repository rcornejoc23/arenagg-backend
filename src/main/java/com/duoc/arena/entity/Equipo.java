package com.duoc.arena.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "equipo")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60)
    @Column(unique = true, nullable = false)
    private String nombre;

    // Sigla corta que se muestra en las partidas, por ejemplo AND
    @NotBlank(message = "El tag es obligatorio")
    @Pattern(regexp = "(?i)^[A-Z0-9]{2,5}$", message = "El tag debe tener de 2 a 5 letras o numeros")
    @Column(unique = true, nullable = false)
    private String tag;

    @NotBlank(message = "El pais es obligatorio")
    @Size(max = 50)
    private String pais;

    public Equipo() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
}
