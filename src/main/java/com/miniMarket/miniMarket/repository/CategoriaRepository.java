package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

    List<Categoria> findByEstadoTrue();
    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Long id);
}
