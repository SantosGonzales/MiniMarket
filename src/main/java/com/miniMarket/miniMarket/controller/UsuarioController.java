package com.miniMarket.miniMarket.controller;

import com.miniMarket.miniMarket.model.Usuario;
import com.miniMarket.miniMarket.service.PerfilService;
import com.miniMarket.miniMarket.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PerfilService perfilService;

    // LISTAR USUARIOS

    @GetMapping("/listar")
    public String listarUsuarios(
            Model model,
            Authentication auth
    ) {

        model.addAttribute("usuarios", usuarioService.listarUsuarios());

        model.addAttribute("perfiles",
                perfilService.listarPerfilesActivos());

        model.addAttribute("usuario",
                new Usuario());

        String usuarioLogueado = auth.getName();

        model.addAttribute("usuarioLogueado",
                usuarioLogueado);

        return "usuarios";
    }

    // GUARDAR USUARIO
    // CREA Y EDITA
    @PostMapping("/guardar")
    public String guardarUsuario(
            @Valid @ModelAttribute Usuario usuario,
            BindingResult result,
            Model model,
            RedirectAttributes flash
    ) {

        // SI ES EDICIÓN Y PASSWORD VIENE VACÍO
        if (usuario.getId() != null &&
                (usuario.getPassword() == null || usuario.getPassword().isBlank())) {

            // OBTENER PASSWORD ACTUAL
            Usuario usuarioBD =
                    usuarioService.obtenerUsuarioPorId(usuario.getId());

            // MANTENER PASSWORD ACTUAL
            usuario.setPassword(usuarioBD.getPassword());

            // SI ESCRIBE NUEVA PASSWORD Y ES MENOR A 4
            if (usuario.getPassword() != null &&
                    !usuario.getPassword().isBlank() &&
                    usuario.getPassword().length() < 4) {

                result.rejectValue(
                        "password",
                        "error.password",
                        "Mínimo 4 caracteres"
                );
            }

        }

        // SI ES NUEVO USUARIO Y PASSWORD VACÍO
        if (usuario.getId() == null &&
                (usuario.getPassword() == null ||
                        usuario.getPassword().isBlank())) {

            result.rejectValue(
                    "password",
                    "error.password",
                    "La contraseña es obligatoria"
            );
        }

        // NUEVO USUARIO -> VALIDAR LONGITUD
        if (usuario.getId() == null &&
                usuario.getPassword() != null &&
                !usuario.getPassword().isBlank() &&
                usuario.getPassword().length() < 4) {

            result.rejectValue(
                    "password",
                    "error.password",
                    "Mínimo 4 caracteres"
            );
        }

        if (result.hasErrors()) {

            model.addAttribute("mostrarModal", true);
            model.addAttribute("usuarios", usuarioService.listarUsuarios());
            model.addAttribute("perfiles", perfilService.listarPerfilesActivos());

            return "usuarios";
        }

        try {
            usuarioService.guardarUsuario(usuario);
            flash.addFlashAttribute(
                    "success",
                    "Usuario guardado correctamente"
            );

        } catch (RuntimeException e) {

            model.addAttribute("mostrarModal", true);

            if (e.getMessage().equals("username")) {

                result.rejectValue(
                        "username",
                        "error.username",
                        "El usuario ya existe"
                );
            }

            if (e.getMessage().equals("email")) {

                result.rejectValue(
                        "email",
                        "error.email",
                        "El correo ya está registrado"
                );
            }

            model.addAttribute(
                    "usuarios",
                    usuarioService.listarUsuarios()
            );

            model.addAttribute(
                    "perfiles",
                    perfilService.listarPerfilesActivos()
            );

            return "usuarios";
        }

        return "redirect:/usuarios/listar";
    }

    // EDITAR USUARIO

    @GetMapping("/editar/{id}")
    public String editarUsuario(
            @PathVariable Long id,
            Model model
    ) {

        Usuario usuario =
                usuarioService.obtenerUsuarioPorId(id);

        model.addAttribute("usuario", usuario);

        model.addAttribute("usuarios",
                usuarioService.listarUsuarios());

        return "usuarios";
    }

    // ELIMINAR USUARIO

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(
            @PathVariable Long id
    ) {

        usuarioService.eliminarUsuario(id);

        return "redirect:/usuarios/listar";
    }

    @GetMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Usuario usuario = usuarioService.obtenerUsuarioPorId(id);

        usuario.setEstado(!usuario.isEstado());

        usuarioService.actualizarUsuario(usuario);

        return "redirect:/usuarios/listar";
    }

}