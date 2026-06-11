package com.miniMarket.miniMarket.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "permisos")
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean dashboard;

    private boolean usuarios;

    private boolean perfiles;

    private boolean categorias;

    private boolean productos;

    /*// RELACION MUCHOS A UNO
    @ManyToOne
    @JoinColumn(name = "perfil_id")
    private Perfil perfil;*/

    //agregue la primera linea
    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "perfil_id")
    private Perfil perfil;

    // ===== GETTERS Y SETTERS =====

    public Long getId() {
        return id;
    }

    public boolean isDashboard() {
        return dashboard;
    }

    public void setDashboard(boolean dashboard) {
        this.dashboard = dashboard;
    }

    public boolean isUsuarios() {
        return usuarios;
    }

    public void setUsuarios(boolean usuarios) {
        this.usuarios = usuarios;
    }

    public boolean isPerfiles() {
        return perfiles;
    }

    public void setPerfiles(boolean perfiles) {
        this.perfiles = perfiles;
    }

    public boolean isCategorias() {
        return categorias;
    }

    public void setCategorias(boolean categorias) {
        this.categorias = categorias;
    }

    public boolean isProductos() {
        return productos;
    }

    public void setProductos(boolean productos) {
        this.productos = productos;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }
}