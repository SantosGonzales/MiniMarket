package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumentoAndIdNot(
            String numeroDocumento,
            Long id
    );

    Optional<Cliente> findByNumeroDocumento(
            String numeroDocumento
    );

}