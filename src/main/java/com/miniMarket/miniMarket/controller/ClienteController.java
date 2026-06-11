package com.miniMarket.miniMarket.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniMarket.miniMarket.model.Cliente;
import com.miniMarket.miniMarket.repository.ClienteRepository;
import com.miniMarket.miniMarket.service.ClienteService;
import com.miniMarket.miniMarket.service.MiApiService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private MiApiService miApiService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/listar")
    public String listar(Model model){

        model.addAttribute(
                "clientes",
                clienteService.listarClientes());

        model.addAttribute(
                "cliente",
                new Cliente());

        return "clientes";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute Cliente cliente,
            BindingResult result,
            Model model){

        //agrege

        // VALIDACIONES SEGÚN TIPO DE DOCUMENTO

        if("DNI".equals(cliente.getTipoDocumento())){

            if(cliente.getNombres() == null ||
                    cliente.getNombres().trim().isEmpty()){

                result.rejectValue(
                        "nombres",
                        "error.nombres",
                        "Los nombres son obligatorios"
                );
            }

            if(cliente.getApellidos() == null ||
                    cliente.getApellidos().trim().isEmpty()){

                result.rejectValue(
                        "apellidos",
                        "error.apellidos",
                        "Los apellidos son obligatorios"
                );
            }
        }

        if("RUC".equals(cliente.getTipoDocumento())){

            if(cliente.getRazonSocial() == null ||
                    cliente.getRazonSocial().trim().isEmpty()){

                result.rejectValue(
                        "razonSocial",
                        "error.razonSocial",
                        "La razón social es obligatoria"
                );
            }
        }

        if(result.hasErrors()){

            model.addAttribute("mostrarModal", true);

            model.addAttribute(
                    "clientes",
                    clienteService.listarClientes());

            return "clientes";
        }

        try{

            clienteService.guardarCliente(cliente);

        }catch(RuntimeException e){

            if(e.getMessage().equals("documento")){

                result.rejectValue(
                        "numeroDocumento",
                        "error.numeroDocumento",
                        "El número de documento ya existe"
                );
            }

            if(e.getMessage().equals("dni")){

                result.rejectValue(
                        "numeroDocumento",
                        "error.numeroDocumento",
                        "El DNI debe tener 8 dígitos"
                );
            }

            if(e.getMessage().equals("ruc")){

                result.rejectValue(
                        "numeroDocumento",
                        "error.numeroDocumento",
                        "El RUC debe tener 11 dígitos"
                );
            }


            if (e.getMessage().equals("dni_incompleto")) {

                result.rejectValue(
                        "nombres",
                        "error.nombres",
                        "Debe completar nombres y apellidos para DNI"
                );

                result.rejectValue(
                        "apellidos",
                        "error.apellidos",
                        "Debe completar nombres y apellidos para DNI"
                );
            }

            if (e.getMessage().equals("ruc_incompleto")) {

                result.rejectValue(
                        "razonSocial",
                        "error.razonSocial",
                        "Debe completar razón social para RUC"
                );
            }

            model.addAttribute("mostrarModal", true);

            model.addAttribute(
                    "clientes",
                    clienteService.listarClientes());

            return "clientes";
        }

        return "redirect:/clientes/listar";
    }

    @GetMapping("/estado/{id}")
    public String estado(@PathVariable Long id){

        Cliente cliente =
                clienteService.obtenerClientePorId(id);

        cliente.setEstado(!cliente.isEstado());

        clienteService.guardarCliente(cliente);

        return "redirect:/clientes/listar";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id){

        clienteService.eliminarCliente(id);

        return "redirect:/clientes/listar";
    }

    @ResponseBody
    @GetMapping("/buscar-documento")
    public ResponseEntity<?> buscarDocumento(
            @RequestParam String tipo,
            @RequestParam String numero){

        try{

            // BUSCAR EN BD

            var clienteBD =
                    clienteRepository
                            .findByNumeroDocumento(numero);

            if(clienteBD.isPresent()){

                return ResponseEntity.ok(clienteBD.get());

            }

            // CONSULTAR API

            String respuesta;

            if("DNI".equals(tipo)){

                respuesta =
                        miApiService.consultarDni(numero);

            }else{

                respuesta =
                        miApiService.consultarRuc(numero);

            }

            System.out.println("RESPUESTA API:");
            System.out.println(respuesta);

            ObjectMapper mapper = new ObjectMapper();

            JsonNode root =
                    mapper.readTree(respuesta);

            Cliente cliente = new Cliente();

            cliente.setNumeroDocumento(numero);
            cliente.setTipoDocumento(tipo);

            JsonNode datos =
                    root.get("datos");

            if("DNI".equals(tipo)){

                cliente.setNombres(
                        datos.get("nombres")
                                .asText()
                );

                cliente.setApellidos(
                        datos.get("ape_paterno")
                                .asText()
                                + " "
                                + datos.get("ape_materno")
                                .asText()
                );

                if(datos.has("domiciliado")
                        && datos.get("domiciliado")
                        .has("direccion")){

                    cliente.setDireccion(
                            datos.get("domiciliado")
                                    .get("direccion")
                                    .asText()
                    );
                }

            }else{

                cliente.setRazonSocial(
                        datos.get("razon_social")
                                .asText()
                );

                cliente.setEstadoSunat(
                        datos.get("estado")
                                .asText()
                );

                cliente.setCondicionSunat(
                        datos.get("condicion")
                                .asText()
                );

                cliente.setNombres("N/A");
                cliente.setApellidos("N/A");

                if(datos.has("domiciliado")
                        && datos.get("domiciliado")
                        .has("direccion")){

                    cliente.setDireccion(
                            datos.get("domiciliado")
                                    .get("direccion")
                                    .asText()
                    );
                }
            }

            System.out.println("CLIENTE DEVUELTO:");
            System.out.println(cliente.getNumeroDocumento());
            System.out.println(cliente.getRazonSocial());
            System.out.println(cliente.getNombres());

            cliente.setEstado(true);

// VALIDACIÓN FINAL ANTES DE GUARDAR
            if ("DNI".equals(tipo)) {

                if (cliente.getNombres() == null || cliente.getApellidos() == null) {
                    return ResponseEntity.badRequest()
                            .body("DNI con datos incompletos");
                }
            }

            if ("RUC".equals(tipo)) {

                if (cliente.getRazonSocial() == null) {
                    return ResponseEntity.badRequest()
                            .body("RUC con datos incompletos");
                }
            }

            // AQUÍ SÍ SE GUARDA
            cliente = clienteRepository.save(cliente);

            return ResponseEntity.ok(cliente);

        }catch(Exception e){

            return ResponseEntity.badRequest()
                    .body("Error consultando documento");

        }
    }

}