package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.CuotaVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuotaVentaRepository
        extends JpaRepository<CuotaVenta, Long> {

    List<CuotaVenta> findByVentaIdOrderByNumeroCuota(Long ventaId);

}
