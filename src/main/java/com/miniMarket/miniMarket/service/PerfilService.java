package com.miniMarket.miniMarket.service;


import com.miniMarket.miniMarket.model.Perfil;
import com.miniMarket.miniMarket.repository.PerfilRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class PerfilService {

    @Autowired
    private PerfilRepository perfilRepository;

    // LISTAR
    public List<Perfil> listarPerfiles() {
        return perfilRepository.findAll();
    }

    public List<Perfil> listarPerfilesActivos() {
        return perfilRepository.findByEstadoTrue();
    }

    // GUARDAR
    public Perfil guardarPerfil(Perfil perfil) {

        String nombre = perfil.getNombre();

        // 🔥 VALIDACIÓN BÁSICA DE NOMBRE VACÍO
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new RuntimeException("El nombre del perfil es obligatorio");
        }

        // NUEVO PERFIL
        if (perfil.getId() == null) {

            if (perfilRepository.existsByNombre(nombre)) {
                throw new RuntimeException("El nombre ya existe");
            }

        }
        // EDITAR PERFIL
        else {

            if (perfilRepository.existsByNombreAndIdNot(nombre, perfil.getId())) {
                throw new RuntimeException("El nombre ya existe");
            }
        }

        return perfilRepository.save(perfil);
    }

    // OBTENER POR ID
    public Perfil obtenerPerfilPorId(Long id) {

        Optional<Perfil> optional = perfilRepository.findById(id);

        return optional.orElse(null);
    }

    // ELIMINAR
    public void eliminarPerfil(Long id) {
        perfilRepository.deleteById(id);
    }
}