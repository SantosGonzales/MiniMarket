package com.miniMarket.miniMarket.service;

import com.miniMarket.miniMarket.model.Cliente;
import com.miniMarket.miniMarket.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    // LISTAR
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    // GUARDAR
    public Cliente guardarCliente(Cliente cliente) {

        // NUEVO CLIENTE
        if (cliente.getId() == null) {

            if (clienteRepository.existsByNumeroDocumento(
                    cliente.getNumeroDocumento())) {

                throw new RuntimeException("documento");
            }

        }
        // EDITAR CLIENTE
        else {

            if (clienteRepository.existsByNumeroDocumentoAndIdNot(
                    cliente.getNumeroDocumento(),
                    cliente.getId())) {

                throw new RuntimeException("documento");
            }

        }

        // VALIDAR DNI Y RUC

        if ("DNI".equals(cliente.getTipoDocumento())) {

            if (cliente.getNumeroDocumento().length() != 8) {

                throw new RuntimeException("dni");
            }

        }

        if ("RUC".equals(cliente.getTipoDocumento())) {

            if (cliente.getNumeroDocumento().length() != 11) {

                throw new RuntimeException("ruc");
            }

        }

        if ("DNI".equals(cliente.getTipoDocumento())) {

            if (cliente.getNombres() == null || cliente.getNombres().trim().isEmpty()) {
                throw new RuntimeException("dni_incompleto");
            }

            if (cliente.getApellidos() == null || cliente.getApellidos().trim().isEmpty()) {
                throw new RuntimeException("dni_incompleto");
            }
        }

        if ("RUC".equals(cliente.getTipoDocumento())) {

            if (cliente.getRazonSocial() == null || cliente.getRazonSocial().trim().isEmpty()) {
                throw new RuntimeException("ruc_incompleto");
            }
        }

        return clienteRepository.save(cliente);
    }

    // OBTENER POR ID
    public Cliente obtenerClientePorId(Long id) {

        return clienteRepository.findById(id)
                .orElse(null);

    }

    // ELIMINAR
    public void eliminarCliente(Long id) {

        clienteRepository.deleteById(id);

    }
}