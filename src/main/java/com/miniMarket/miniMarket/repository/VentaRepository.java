package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VentaRepository
        extends JpaRepository<Venta, Long> {

    Optional<Venta>
    findTopByOrderByIdDesc();


}