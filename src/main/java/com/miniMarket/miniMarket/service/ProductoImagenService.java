package com.miniMarket.miniMarket.service;

import ch.qos.logback.core.model.Model;
import com.miniMarket.miniMarket.model.Categoria;
import com.miniMarket.miniMarket.model.Producto;
import com.miniMarket.miniMarket.model.ProductoImagen;
import com.miniMarket.miniMarket.repository.ProductoImagenRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ProductoImagenService {

    @Autowired
    private ProductoImagenRepository productoImagenRepository;

    public ProductoImagen guardarImagen(ProductoImagen imagen) {
        return productoImagenRepository.save(imagen);
    }

    @Transactional
    public void eliminarImagen(Long id) {

        ProductoImagen imagen = productoImagenRepository.findById(id)
                .orElse(null);

        if (imagen != null) {

            try {
                String rutaRelativa = imagen.getNombreImagen();
                File file = new File(System.getProperty("user.dir") + "/" + rutaRelativa);

                if (file.exists()) {
                    file.delete();
                }

            } catch (Exception e) {
                System.out.println("Error eliminando archivo: " + e.getMessage());
            }

            productoImagenRepository.deleteById(id);
        }
    }
}