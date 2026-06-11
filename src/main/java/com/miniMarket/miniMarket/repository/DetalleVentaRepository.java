package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleVentaRepository
        extends JpaRepository<DetalleVenta, Long> {
}