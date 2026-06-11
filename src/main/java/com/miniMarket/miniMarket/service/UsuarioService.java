package com.miniMarket.miniMarket.service;

import com.miniMarket.miniMarket.model.Usuario;
import com.miniMarket.miniMarket.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // LISTAR USUARIOS
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // GUARDAR USUARIO
    public Usuario guardarUsuario(Usuario usuario) {

        // NUEVO USUARIO
        if (usuario.getId() == null) {

            if (usuarioRepository.existsByUsername(usuario.getUsername())) {
                throw new RuntimeException("username");
            }

            if (usuarioRepository.existsByEmail(usuario.getEmail())) {
                throw new RuntimeException("email");
            }

        }

        // EDITAR USUARIO
        else {

            Usuario usuarioBD =
                    obtenerUsuarioPorId(usuario.getId());

            // MANTENER FECHA
            usuario.setFechaCreacion(
                    usuarioBD.getFechaCreacion()
            );

            // VALIDAR USERNAME
            if (usuarioRepository.existsByUsernameAndIdNot(
                    usuario.getUsername(),
                    usuario.getId()
            )) {

                throw new RuntimeException("username");
            }

            // VALIDAR EMAIL
            if (usuarioRepository.existsByEmailAndIdNot(
                    usuario.getEmail(),
                    usuario.getId()
            )) {

                throw new RuntimeException("email");
            }

            // MANTENER PASSWORD SI VIENE VACÍA
            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {

                usuario.setPassword(usuarioBD.getPassword());
            }
        }

        usuario.setUsername(usuario.getUsername().trim());
        usuario.setEmail(usuario.getEmail().trim());

        return usuarioRepository.save(usuario);
    }

    // es sobre el estado del usuario
    public Usuario actualizarUsuario(Usuario usuario) {

        return usuarioRepository.save(usuario);

    }



    // OBTENER USUARIO POR ID
    public Usuario obtenerUsuarioPorId(Long id) {

        Optional<Usuario> optional = usuarioRepository.findById(id);

        if (optional.isPresent()) {
            return optional.get();
        }

        return null;
    }

    // ELIMINAR USUARIO
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    // CONTAR USUARIOS
    public long contarUsuarios() {
        return usuarioRepository.count();
    }

    // VALIDAR SI EXISTE
    public boolean existeUsuario(Long id) {
        return usuarioRepository.existsById(id);
    }

    public Usuario buscarPorUsername(String username) {

        return usuarioRepository.findByUsername(username)
                .orElse(null);
    }

}