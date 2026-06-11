package com.miniMarket.miniMarket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "perfiles")
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del perfil es obligatorio")
    @Size(min = 3, message = "Mínimo 3 caracteres")
    @Column(nullable = false, unique = true)
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 5, message = "Mínimo 5 caracteres")
    private String descripcion;

    private boolean estado = true;

    private LocalDate fechaCreacion = LocalDate.now();

    //  1 PERFIL = 1 PERMISO
    @OneToOne(mappedBy = "perfil", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Permiso permiso;

    // ===== GETTERS Y SETTERS =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Permiso getPermiso() {
        return permiso;
    }

    public void setPermiso(Permiso permiso) {
        this.permiso = permiso;
    }
}