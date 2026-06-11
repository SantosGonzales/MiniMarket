package com.miniMarket.miniMarket.service;

import com.miniMarket.miniMarket.model.Categoria;
import com.miniMarket.miniMarket.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    // LISTAR
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    // GUARDAR
    public Categoria guardarCategoria(Categoria categoria) {

        // NUEVA CATEGORÍA
        if (categoria.getId() == null) {

            if (categoriaRepository.existsByNombre(categoria.getNombre())) {

                throw new RuntimeException("nombre");
            }
        }

        // EDITAR CATEGORÍA
        else {

            if (categoriaRepository.existsByNombreAndIdNot(
                    categoria.getNombre(),
                    categoria.getId()
            )) {

                throw new RuntimeException("nombre");
            }
        }

        return categoriaRepository.save(categoria);
    }
    // OBTENER POR ID
    public Categoria obtenerCategoriaPorId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    // ELIMINAR
    public void eliminarCategoria(Long id) {
        categoriaRepository.deleteById(id);
    }

    //listar por categorias Activas
    public List<Categoria> listarCategoriasActivas() {

        return categoriaRepository.findByEstadoTrue();

    }
}