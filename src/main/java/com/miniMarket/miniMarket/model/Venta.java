package com.miniMarket.miniMarket.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroVenta;

    private LocalDate fecha;

    private Double total;

    private String formaPago;

    private String estadoVenta = "REGISTRADA";

    private String estadoSunat = "SIN EMITIR";

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(
            mappedBy = "venta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<DetalleVenta> detalles =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "venta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PagoVenta> pagos =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "venta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CuotaVenta> cuotas =
            new ArrayList<>();


    //agregue esto:
    private String tipoPago = "CONTADO";

    private Double pagoInicial = 0.0;

    private Double deuda = 0.0;

    private Integer numeroCuotas;

    private Double interes;

    private Integer cuotasPagadas = 0;

    private String intervaloPago;


    //AGREGUE ESTO POR SI LAS DUDAS
    @PrePersist
    public void prePersist(){

        this.fecha = LocalDate.now();

    }


    //POR AICASO NO HAY SETIDE

    public Long getId() {
        return id;
    }

    public String getNumeroVenta() {
        return numeroVenta;
    }

    public void setNumeroVenta(String numeroVenta) {
        this.numeroVenta = numeroVenta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public String getEstadoVenta() {
        return estadoVenta;
    }

    public void setEstadoVenta(String estadoVenta) {
        this.estadoVenta = estadoVenta;
    }

    public String getEstadoSunat() {
        return estadoSunat;
    }

    public void setEstadoSunat(String estadoSunat) {
        this.estadoSunat = estadoSunat;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
    }

    public String getTipoPago() {
        return tipoPago;
    }

    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
    }

    public Double getPagoInicial() {
        return pagoInicial;
    }

    public void setPagoInicial(Double pagoInicial) {
        this.pagoInicial = pagoInicial;
    }

    public Double getDeuda() {
        return deuda;
    }

    public void setDeuda(Double deuda) {
        this.deuda = deuda;
    }

    public Integer getNumeroCuotas() {
        return numeroCuotas;
    }

    public void setNumeroCuotas(Integer numeroCuotas) {
        this.numeroCuotas = numeroCuotas;
    }

    public Double getInteres() {
        return interes;
    }

    public void setInteres(Double interes) {
        this.interes = interes;
    }

    public Integer getCuotasPagadas() {
        return cuotasPagadas;
    }

    public void setCuotasPagadas(Integer cuotasPagadas) {
        this.cuotasPagadas = cuotasPagadas;
    }

    public String getIntervaloPago() {
        return intervaloPago;
    }

    public void setIntervaloPago(String intervaloPago) {
        this.intervaloPago = intervaloPago;
    }

    public List<CuotaVenta> getCuotas() {
        return cuotas;
    }

    public void setCuotas(List<CuotaVenta> cuotas) {
        this.cuotas = cuotas;
    }

    public List<PagoVenta> getPagos() {
        return pagos;
    }

    public void setPagos(List<PagoVenta> pagos) {
        this.pagos = pagos;
    }

    //AGREGUE ESTO PARA facilitará guardar la venta completa

    public void agregarDetalle(DetalleVenta detalle){

        detalle.setVenta(this);

        this.detalles.add(detalle);

    }


}