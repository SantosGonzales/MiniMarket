package com.miniMarket.miniMarket.controller;

import com.miniMarket.miniMarket.model.Producto;
import com.miniMarket.miniMarket.service.CategoriaService;
import com.miniMarket.miniMarket.service.ProductoImagenService;
import com.miniMarket.miniMarket.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import com.miniMarket.miniMarket.model.Categoria;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import com.miniMarket.miniMarket.model.ProductoImagen;
@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoImagenService productoImagenService;

    // ===== LISTAR =====
    @GetMapping("/listar")
    public String listarProductos(Model model) {

        model.addAttribute("productos", productoService.listarProductos());
        model.addAttribute("categorias", categoriaService.listarCategoriasActivas());
        model.addAttribute("producto", new Producto());
        model.addAttribute("modo", "nuevo");

        return "productos";
    }

    // ===== GUARDAR =====
    @PostMapping("/guardar")
    public String guardarProducto(
            @ModelAttribute Producto producto,
            @RequestParam("archivoImagen") MultipartFile[] archivoImagen,
            Model model
    ) {

        String modo = (producto.getId() == null) ? "nuevo" : "editar";

        try {

            // ===== CATEGORIA =====
            if (producto.getCategoriaId() != null) {

                Categoria categoria = new Categoria();
                categoria.setId(producto.getCategoriaId());

                producto.setCategoria(categoria);
            }

            // ===== SI ES EDICION =====
            if (producto.getId() != null) {

                Producto productoBD =
                        productoService.obtenerProductoPorId(producto.getId());

                if (productoBD != null) {

                    productoBD.setNombre(producto.getNombre());
                    productoBD.setDescripcion(producto.getDescripcion());
                    productoBD.setPrecio(producto.getPrecio());
                    productoBD.setStock(producto.getStock());
                    productoBD.setStockMinimo(producto.getStockMinimo());
                    productoBD.setEstado(producto.getEstado());
                    productoBD.setCategoria(producto.getCategoria());
                    productoBD.setCategoriaId(producto.getCategoriaId());

                    producto = productoBD;
                }
            }

            // ===== GUARDAR PRODUCTO PARA GENERAR ID =====
            producto = productoService.guardarProducto(producto);

            // ===== RUTA =====
            Path projectPath = Paths.get("").toAbsolutePath();

            String basePath = projectPath
                    .resolve("img")
                    .resolve(String.valueOf(producto.getId()))
                    .toString()
                    + File.separator;

            File carpeta = new File(basePath);

            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            // ===== GUARDAR IMAGENES =====
            // ===== GUARDAR IMAGENES =====
            if (archivoImagen != null &&
                    archivoImagen.length > 0 &&
                    archivoImagen[0].getSize() > 0) {

                for (MultipartFile archivo : archivoImagen) {

                    if (!archivo.isEmpty()) {

                        String nombreOriginal =
                                archivo.getOriginalFilename()
                                        .replace(" ", "_");

                        String nombreArchivo =
                                UUID.randomUUID() + "_" + nombreOriginal;

                        File destino =
                                new File(basePath + nombreArchivo);

                        archivo.transferTo(destino);

                        ProductoImagen imagen =
                                new ProductoImagen();

                        imagen.setNombreImagen(
                                "img/" + producto.getId() + "/" + nombreArchivo
                        );

                        imagen.setProducto(producto);

                        // GUARDAR DIRECTAMENTE EN BD
                        productoImagenService.guardarImagen(imagen);

                        System.out.println("IMAGEN GUARDADA EN BD");
                    }
                }
            }
        } catch (RuntimeException | IOException e) {

            e.printStackTrace();

            model.addAttribute("mostrarModal", true);
            model.addAttribute("producto", producto);
            model.addAttribute("productos", productoService.listarProductos());
            model.addAttribute("categorias", categoriaService.listarCategoriasActivas());
            model.addAttribute("modo", modo);
            model.addAttribute("error", e.getMessage());

            return "productos";
        }

        return "redirect:/productos/listar";
    }

    // ===== EDITAR =====
    @GetMapping("/editar/{id}")
    public String editarProducto(@PathVariable Long id, Model model) {

        Producto producto =
                productoService.obtenerProductoPorId(id);

        if (producto.getCategoria() != null) {

            producto.setCategoriaId(
                    producto.getCategoria().getId()
            );
        }

        model.addAttribute("producto", producto);
        model.addAttribute("productos", productoService.listarProductos());
        model.addAttribute("categorias", categoriaService.listarCategoriasActivas());
        model.addAttribute("modo", "editar");
        model.addAttribute("mostrarModal", true);

        return "productos";
    }

    // ===== ELIMINAR =====
    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id) {

        productoService.eliminarProducto(id);

        return "redirect:/productos/listar";
    }

    // ===== CAMBIAR ESTADO =====
    @GetMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Producto producto =
                productoService.obtenerProductoPorId(id);

        if (producto != null) {

            producto.setEstado(!producto.getEstado());

            // ===== RECUPERAR CATEGORIA =====

            if (producto.getCategoria() != null) {

                producto.setCategoriaId(
                        producto.getCategoria().getId()
                );

            }

            productoService.guardarProducto(producto);

        }

        return "redirect:/productos/listar";
    }

    // ===== ELIMINAR IMAGEN =====
    @GetMapping("/imagen/eliminar/{id}")
    public String eliminarImagen(@PathVariable Long id) {

        productoImagenService.eliminarImagen(id);

        return "redirect:/productos/listar";
    }
}