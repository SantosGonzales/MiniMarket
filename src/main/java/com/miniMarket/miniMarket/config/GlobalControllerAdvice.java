package com.miniMarket.miniMarket.config;

import com.miniMarket.miniMarket.model.Permiso;
import com.miniMarket.miniMarket.model.Usuario;
import com.miniMarket.miniMarket.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private UsuarioService usuarioService;

    @ModelAttribute("permiso")
    public Permiso obtenerPermiso(Authentication authentication) {

        if (authentication == null) {
            return null;
        }

        String username = authentication.getName();
        Usuario usuario = usuarioService.buscarPorUsername(username);

        if (usuario != null && usuario.getPerfil() != null) {
            return usuario.getPerfil().getPermiso();
        }

        return null;
    }
}
