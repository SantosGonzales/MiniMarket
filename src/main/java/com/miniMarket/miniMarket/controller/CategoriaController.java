package com.miniMarket.miniMarket.controller;

import com.miniMarket.miniMarket.model.Categoria;
import com.miniMarket.miniMarket.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    // LISTAR
    @GetMapping("/listar")
    public String listarCategorias(Model model) {

        model.addAttribute("categorias",
                categoriaService.listarCategorias());

        model.addAttribute("categoria",
                new Categoria());

        return "categorias";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarCategoria(
            @Valid @ModelAttribute Categoria categoria,
            BindingResult result,
            Model model
    ) {

        if(result.hasErrors()) {

            model.addAttribute("mostrarModal", true);

            model.addAttribute(
                    "categorias",
                    categoriaService.listarCategorias()
            );

            return "categorias";
        }

        try {

            categoriaService.guardarCategoria(categoria);

        } catch (RuntimeException e) {

            model.addAttribute("mostrarModal", true);

            if(e.getMessage().equals("nombre")) {

                result.rejectValue(
                        "nombre",
                        "error.nombre",
                        "La categoría ya existe"
                );
            }

            model.addAttribute(
                    "categorias",
                    categoriaService.listarCategorias()
            );

            return "categorias";
        }

        return "redirect:/categorias/listar";
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarCategoria(
            @PathVariable Long id,
            Model model
    ) {

        model.addAttribute("categoria",
                categoriaService.obtenerCategoriaPorId(id));

        model.addAttribute("categorias",
                categoriaService.listarCategorias());

        return "categorias";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id) {

        categoriaService.eliminarCategoria(id);

        return "redirect:/categorias/listar";
    }

    // CAMBIAR ESTADO
    @GetMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Categoria categoria =
                categoriaService.obtenerCategoriaPorId(id);

        categoria.setEstado(!categoria.isEstado());

        categoriaService.guardarCategoria(categoria);

        return "redirect:/categorias/listar";
    }
}