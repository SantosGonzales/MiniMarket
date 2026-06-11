package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

    // ===== VALIDAR NOMBRE EXISTENTE =====

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(
            String nombre,
            Long id
    );
}