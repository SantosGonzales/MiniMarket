package com.miniMarket.miniMarket.controller;

import com.miniMarket.miniMarket.model.*;
import com.miniMarket.miniMarket.repository.*;
import com.miniMarket.miniMarket.service.*;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.miniMarket.miniMarket.dto.PagoCuotaRequest;
import com.miniMarket.miniMarket.dto.DetallePagoRequest;
@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private CuotaVentaRepository cuotaVentaRepository;

    @Autowired
    private PagoVentaRepository pagoVentaRepository;

    @GetMapping("/listar")
    public String listar(Model model){

        model.addAttribute(
                "ventas",
                ventaRepository.findAll()
        );

        model.addAttribute(
                "clientes",
                clienteService.listarClientes()
        );

        model.addAttribute(
                "productos",
                productoService.listarProductos()
        );

        model.addAttribute(
                "venta",
                new Venta()
        );

        return "ventas";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Venta venta,
            Authentication auth
    ){

        String username =
                auth.getName();

        Usuario usuario =
                usuarioRepository
                        .findByUsername(username)
                        .orElseThrow();

        venta.setUsuario(usuario);

        //agregeue solo por emergencia
        System.out.println(
                "CLIENTE: "
                        + venta.getCliente().getId()
        );

        System.out.println(
                "DETALLES: "
                        + venta.getDetalles().size()
        );

        ventaService.guardarVenta(venta);

        return "redirect:/ventas/listar";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id){

        ventaRepository.deleteById(id);

        return "redirect:/ventas/listar";
    }

    @GetMapping("/detalle/{id}")
    @ResponseBody
    public Venta obtenerDetalle(@PathVariable Long id){

        return ventaService.obtenerPorId(id);

    }

    @PostMapping("/pagar-cuota")
    @ResponseBody
    public String pagarCuota(
            @RequestBody PagoCuotaRequest request
    ){

        Long cuotaId =
                request.getCuotaId();

        String metodoPago =
                request.getMetodoPago();

        System.out.println(
                "CUOTA: " + cuotaId
        );

        System.out.println(
                "METODO: " + metodoPago
        );

        System.out.println(
                "PAGOS: " +
                        request.getPagos().size()
        );

        CuotaVenta cuota =
                cuotaVentaRepository.findById(cuotaId)
                        .orElseThrow();

        if ("PAGADA".equals(cuota.getEstado())) {

            return "redirect:/ventas/listar";

        }

        Venta venta =
                cuota.getVenta();

        for(
                DetallePagoRequest detalle :
                request.getPagos()
        ){

            System.out.println(detalle.getMetodoPago() + " -> " + detalle.getMonto());

            PagoVenta pago =
                    new PagoVenta();

            pago.setVenta(venta);

            pago.setCuota(cuota);

            pago.setMetodoPago(
                    detalle.getMetodoPago()
            );

            pago.setMonto(
                    detalle.getMonto()
            );

            pagoVentaRepository.save(pago);

        }

        cuota.setEstado("PAGADA");

        cuota.setFechaPago(LocalDate.now());

        cuota.setFormaPago(metodoPago);

        cuotaVentaRepository.save(cuota);

        long pagadas =
                venta.getCuotas()
                        .stream()
                        .filter(c ->
                                "PAGADA".equals(
                                        c.getEstado()
                                )
                        )
                        .count();

        venta.setCuotasPagadas(
                (int) pagadas
        );

        double deudaRestante =
                venta.getCuotas()
                        .stream()
                        .filter(c ->
                                !"PAGADA".equals(
                                        c.getEstado()
                                )
                        )
                        .mapToDouble(
                                CuotaVenta::getMonto
                        )
                        .sum();

        venta.setDeuda(
                deudaRestante
        );

        if(
                pagadas ==
                        venta.getNumeroCuotas()
        ){

            venta.setEstadoVenta(
                    "PAGADA"
            );

        }

        ventaRepository.save(venta);

        return "redirect:/ventas/listar";
    }

}
