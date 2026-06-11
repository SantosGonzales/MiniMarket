package com.miniMarket.miniMarket.service;
import org.springframework.transaction.annotation.Transactional;
import com.miniMarket.miniMarket.model.Categoria;
import com.miniMarket.miniMarket.model.Producto;
import com.miniMarket.miniMarket.model.ProductoImagen;
import com.miniMarket.miniMarket.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    // ===== LISTAR =====
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    // ===== GUARDAR =====
    @Transactional
    public Producto guardarProducto(Producto producto) {

        // ===== VALIDACIONES =====
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre es obligatorio");
        }

        if (producto.getDescripcion() == null || producto.getDescripcion().trim().isEmpty()) {
            throw new RuntimeException("La descripción es obligatoria");
        }

        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            throw new RuntimeException("El precio debe ser mayor a 0");
        }

        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new RuntimeException("El stock no puede ser negativo");
        }

        if (producto.getStockMinimo() == null || producto.getStockMinimo() < 0) {
            throw new RuntimeException("El stock mínimo no puede ser negativo");
        }

        if (producto.getCategoriaId() == null) {
            throw new RuntimeException("Seleccione una categoría");
        }

        // ===== CATEGORIA =====
        Categoria categoria = new Categoria();
        categoria.setId(producto.getCategoriaId());

        producto.setCategoria(categoria);

        // ===== ESTADO =====
        if (producto.getEstado() == null) {
            producto.setEstado(true);
        }

        // ===== ASEGURAR RELACION BIDIRECCIONAL =====
        if (producto.getImagenes() != null
                && !producto.getImagenes().isEmpty()) {

            for (ProductoImagen imagen : producto.getImagenes()) {

                imagen.setProducto(producto);
            }
        }

        // ===== DEBUG =====
        System.out.println(
                "TOTAL IMAGENES ANTES SAVE: "
                        + producto.getImagenes().size()
        );

        // ===== GUARDAR Y FORZAR =====
        Producto productoGuardado =
                productoRepository.saveAndFlush(producto);

        // ===== DEBUG =====
        System.out.println(
                "TOTAL IMAGENES DESPUES SAVE: "
                        + productoGuardado.getImagenes().size()
        );

        return productoGuardado;
    }

    // ===== OBTENER =====
    public Producto obtenerProductoPorId(Long id) {

        return productoRepository
                .findById(id)
                .orElse(null);
    }

    // ===== ELIMINAR =====
    @Transactional
    public void eliminarProducto(Long id) {

        Producto producto =
                obtenerProductoPorId(id);

        if (producto != null) {

            productoRepository.delete(producto);
        }
    }
}