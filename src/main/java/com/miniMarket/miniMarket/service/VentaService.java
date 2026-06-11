package com.miniMarket.miniMarket.service;

import com.miniMarket.miniMarket.model.DetalleVenta;
import com.miniMarket.miniMarket.model.Producto;
import com.miniMarket.miniMarket.model.Venta;
import com.miniMarket.miniMarket.repository.ProductoRepository;
import com.miniMarket.miniMarket.repository.VentaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import com.miniMarket.miniMarket.model.CuotaVenta;
import com.miniMarket.miniMarket.repository.CuotaVentaRepository;
@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CuotaVentaRepository cuotaVentaRepository;

    @Transactional
    public Venta guardarVenta(Venta venta) {

        // VALIDACIONES

        if (venta.getCliente() == null ||
                venta.getCliente().getId() == null) {

            throw new RuntimeException(
                    "Debe seleccionar un cliente"
            );
        }

        if (venta.getDetalles() == null ||
                venta.getDetalles().isEmpty()) {

            throw new RuntimeException(
                    "Debe agregar al menos un producto"
            );
        }

        // DATOS AUTOMATICOS

        venta.setFecha(LocalDate.now());

        venta.setNumeroVenta(
                generarNumeroVenta()
        );

        venta.setEstadoVenta(
                "PENDIENTE_PAGO"
        );

        venta.setEstadoSunat(
                "SIN EMITIR"
        );

        Double total = 0.0;

        // RECORRER DETALLE

        for (DetalleVenta detalle :
                venta.getDetalles()) {

            if (detalle.getProducto() == null ||
                    detalle.getProducto().getId() == null) {

                throw new RuntimeException(
                        "Producto inválido"
                );
            }

            Producto producto =
                    productoRepository
                            .findById(
                                    detalle.getProducto().getId()
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Producto no encontrado"
                                    )
                            );

            // VALIDAR STOCK

            if (producto.getStock()
                    < detalle.getCantidad()) {

                throw new RuntimeException(
                        "Stock insuficiente para: "
                                + producto.getNombre()
                );
            }

            // DESCONTAR STOCK

            producto.setStock(
                    producto.getStock()
                            - detalle.getCantidad()
            );

            productoRepository.save(producto);

            // PRECIO ACTUAL

            detalle.setPrecioUnitario(
                    producto.getPrecio()
            );

            detalle.setSubtotal(
                    producto.getPrecio()
                            * detalle.getCantidad()
            );

            detalle.setVenta(venta);

            total += detalle.getSubtotal();
        }

        venta.setTotal(total);

        // =========================
        // CONTADO
        // =========================

        if("CONTADO".equals(venta.getTipoPago())){

            venta.setPagoInicial(total);

            venta.setDeuda(0.0);

            venta.setNumeroCuotas(null);

            venta.setInteres(0.0);

            venta.setCuotasPagadas(0);

            venta.setIntervaloPago(null);
        }

        // =========================
        // CREDITO
        // =========================

        if("CREDITO".equals(venta.getTipoPago())){

            Double pagoInicial =
                    venta.getPagoInicial() != null
                            ? venta.getPagoInicial()
                            : 0.0;

            Double interes =
                    venta.getInteres() != null
                            ? venta.getInteres()
                            : 0.0;

            Integer numeroCuotas =
                    venta.getNumeroCuotas() != null
                            ? venta.getNumeroCuotas()
                            : 1;

            Integer intervalo =
                    venta.getIntervaloPago() != null
                            ? Integer.parseInt(
                            venta.getIntervaloPago()
                    )
                            : 30;

            Double deudaInicial =
                    total - pagoInicial;

            Double montoInteres =
                    deudaInicial * interes / 100;

            Double montoFinanciar =
                    deudaInicial + montoInteres;

            venta.setDeuda(montoFinanciar);

            venta.setEstadoVenta(
                    "PENDIENTE_PAGO"
            );

            venta.getCuotas().clear();

            Double montoCuota =
                    montoFinanciar / numeroCuotas;

            for(int i = 1;
                i <= numeroCuotas;
                i++){

                CuotaVenta cuota =
                        new CuotaVenta();

                cuota.setNumeroCuota(i);

                cuota.setMonto(montoCuota);

                cuota.setEstado(
                        "PENDIENTE"
                );

                cuota.setFechaVencimiento(
                        LocalDate.now()
                                .plusDays(
                                        (long) intervalo * i
                                )
                );

                cuota.setVenta(venta);

                venta.getCuotas()
                        .add(cuota);
            }

        }

        return ventaRepository.save(venta);
    }

    private String generarNumeroVenta() {

        var ultimaVenta =
                ventaRepository
                        .findTopByOrderByIdDesc();

        int correlativo = 1;

        if (ultimaVenta.isPresent()) {

            correlativo =
                    ultimaVenta.get()
                            .getId()
                            .intValue() + 1;
        }

        return String.format(
                "NV-%06d",
                correlativo
        );
    }

    @Transactional
    public Venta obtenerPorId(Long id){

        return ventaRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Venta no encontrada"
                        )
                );
    }

    public java.util.List<Venta> listarVentas() {

        return ventaRepository.findAll();

    }

}