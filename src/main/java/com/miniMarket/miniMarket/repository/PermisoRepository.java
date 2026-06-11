package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
    Optional<Permiso> findByPerfilId(Long perfilId);
    void deleteByPerfilId(Long perfilId);
}