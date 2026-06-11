package com.miniMarket.miniMarket.controller;

import com.miniMarket.miniMarket.model.Perfil;
import com.miniMarket.miniMarket.model.Permiso;
import com.miniMarket.miniMarket.model.Usuario;
import com.miniMarket.miniMarket.repository.PermisoRepository;
import com.miniMarket.miniMarket.service.PerfilService;
import com.miniMarket.miniMarket.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/perfiles")
public class PerfilController {

    @Autowired
    private PerfilService perfilService;

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private UsuarioService usuarioService;

    // LISTAR
    @GetMapping("/listar")
    public String listarPerfiles(Model model) {

        model.addAttribute("perfiles", perfilService.listarPerfiles());
        model.addAttribute("perfil", new Perfil());
        model.addAttribute("modo", "nuevo"); // 🔥 IMPORTANTE

        return "perfiles";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardarPerfil(

            @Valid @ModelAttribute Perfil perfil,
            BindingResult result,
            Model model,

            @RequestParam(required = false) Boolean dashboard,
            @RequestParam(required = false) Boolean usuarios,
            @RequestParam(required = false) Boolean perfiles,
            @RequestParam(required = false) Boolean categorias,
            @RequestParam(required = false) Boolean productos
    ) {

        // VALIDACIÓN PERMISOS
        boolean tienePermisos =
                Boolean.TRUE.equals(dashboard) ||
                        Boolean.TRUE.equals(usuarios) ||
                        Boolean.TRUE.equals(perfiles) ||
                        Boolean.TRUE.equals(categorias) ||
                        Boolean.TRUE.equals(productos);

        // 🔥 DETECTAR MODO (NUEVO O EDITAR)
        String modo = (perfil.getId() == null) ? "nuevo" : "editar";

        if (result.hasErrors() || !tienePermisos) {

            if (!tienePermisos) {
                model.addAttribute("errorPermisos", "Seleccione al menos un permiso");
            }

            model.addAttribute("mostrarModal", true);
            model.addAttribute("perfil", perfil);
            model.addAttribute("perfiles", perfilService.listarPerfiles());
            model.addAttribute("modo", modo); // 🔥 FIX DEL TÍTULO

            return "perfiles";
        }

        try {

            // 1. GUARDAR PERFIL
            Perfil perfilGuardado = perfilService.guardarPerfil(perfil);

            // 2. PERMISO (CREAR O ACTUALIZAR)
            Permiso permiso = permisoRepository
                    .findByPerfilId(perfilGuardado.getId())
                    .orElse(new Permiso());

            // 3. ASIGNAR PERMISOS
            permiso.setDashboard(Boolean.TRUE.equals(dashboard));
            permiso.setUsuarios(Boolean.TRUE.equals(usuarios));
            permiso.setPerfiles(Boolean.TRUE.equals(perfiles));
            permiso.setCategorias(Boolean.TRUE.equals(categorias));
            permiso.setProductos(Boolean.TRUE.equals(productos));

            permiso.setPerfil(perfilGuardado);

            // 4. GUARDAR PERMISO
            permisoRepository.save(permiso);

        } catch (RuntimeException e) {

            model.addAttribute("mostrarModal", true);
            model.addAttribute("perfiles", perfilService.listarPerfiles());
            model.addAttribute("perfil", perfil);
            model.addAttribute("modo", modo); // 🔥 FIX IMPORTANTE

            result.rejectValue(
                    "nombre",
                    "error.nombre",
                    e.getMessage()
            );

            return "perfiles";
        }

        return "redirect:/perfiles/listar";
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editarPerfil(@PathVariable Long id, Model model) {

        Perfil perfil = perfilService.obtenerPerfilPorId(id);

        model.addAttribute("perfil", perfil);
        model.addAttribute("perfiles", perfilService.listarPerfiles());
        model.addAttribute("modo", "editar"); // 🔥 IMPORTANTE

        return "perfiles";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarPerfil(@PathVariable Long id) {

        perfilService.eliminarPerfil(id);

        return "redirect:/perfiles/listar";
    }

    // CAMBIAR ESTADO
    @GetMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Perfil perfil = perfilService.obtenerPerfilPorId(id);

        if (perfil != null) {
            perfil.setEstado(!perfil.isEstado());
            perfilService.guardarPerfil(perfil);
        }

        return "redirect:/perfiles/listar";
    }
}