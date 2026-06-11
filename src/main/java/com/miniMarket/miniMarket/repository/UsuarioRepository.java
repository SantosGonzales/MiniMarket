package com.miniMarket.miniMarket.repository;

import com.miniMarket.miniMarket.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
    boolean existsByEmail(String email);
    Optional<Usuario> findByUsername(String username);
    boolean existsByEmailAndIdNot(String email, Long id);

}