package com.miniMarket.miniMarket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    //@NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    //siento que falta restriccion aqui
    private String razonSocial;

    @NotBlank(message = "Seleccione el tipo de documento")
    private String tipoDocumento;

    @NotBlank(message = "Ingrese el número de documento")
    @Column(unique = true)
    private String numeroDocumento;

   // @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    //@NotBlank(message = "La dirección es obligatoria")
    private String direccion;

    //@Email(message = "Correo inválido")
    private String correo;

    private boolean estado = true;

    //egregue esto pero nose si estara bien
    private String condicionSunat;
    private String estadoSunat;

    // GETTERS Y SETTERS


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getCondicionSunat() {
        return condicionSunat;
    }

    public void setCondicionSunat(String condicionSunat) {
        this.condicionSunat = condicionSunat;
    }

    public String getEstadoSunat() {
        return estadoSunat;
    }

    public void setEstadoSunat(String estadoSunat) {
        this.estadoSunat = estadoSunat;
    }
}