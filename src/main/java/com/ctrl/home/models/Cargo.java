package com.ctrl.home.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Entity
@Table(name = "cargos")
public class Cargo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del cargo es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @Size(max = 1000)
    @Column(name = "tareas_principales", length = 1000)
    private String tareasPrincipales;

    @Size(max = 1000)
    @Column(name = "tareas_secundarias", length = 1000)
    private String tareasSecundarias;

    @Size(max = 500)
    @Column(length = 500)
    private String otros;

    @OneToMany(mappedBy = "cargo", fetch = FetchType.LAZY)
    private List<Usuario> usuarios;

    public Cargo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTareasPrincipales() { return tareasPrincipales; }
    public void setTareasPrincipales(String tareasPrincipales) { this.tareasPrincipales = tareasPrincipales; }

    public String getTareasSecundarias() { return tareasSecundarias; }
    public void setTareasSecundarias(String tareasSecundarias) { this.tareasSecundarias = tareasSecundarias; }

    public String getOtros() { return otros; }
    public void setOtros(String otros) { this.otros = otros; }

    public List<Usuario> getUsuarios() { return usuarios; }
    public void setUsuarios(List<Usuario> usuarios) { this.usuarios = usuarios; }
}
