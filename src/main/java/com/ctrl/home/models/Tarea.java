package com.ctrl.home.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tareas")
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la tarea es obligatorio")
    @Size(max = 200, message = "El nombre no puede superar los 200 caracteres")
    @Column(nullable = false, length = 200)
    private String nombre;

    @Size(max = 1000, message = "Las actividades no pueden superar los 1000 caracteres")
    @Column(name = "actividades_a_realizar", length = 1000)
    private String actividadesARealizar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_a_cargo_id")
    private Usuario personaACargo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyectos proyecto;

    public Tarea() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getActividadesARealizar() { return actividadesARealizar; }
    public void setActividadesARealizar(String actividadesARealizar) {
        this.actividadesARealizar = actividadesARealizar;
    }

    public Usuario getPersonaACargo() { return personaACargo; }
    public void setPersonaACargo(Usuario personaACargo) { this.personaACargo = personaACargo; }

    public Proyectos getProyecto() { return proyecto; }
    public void setProyecto(Proyectos proyecto) { this.proyecto = proyecto; }
}
