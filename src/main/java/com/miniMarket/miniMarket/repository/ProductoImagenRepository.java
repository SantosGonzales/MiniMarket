package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.ProductoImagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoImagenRepository
        extends JpaRepository<ProductoImagen, Long> {


    // ===== BUSCAR IMAGENES POR PRODUCTO =====

    List<ProductoImagen> findByProductoId(Long productoId);
}