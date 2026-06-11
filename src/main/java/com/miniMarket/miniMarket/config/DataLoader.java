package com.miniMarket.miniMarket.config;

import com.miniMarket.miniMarket.model.Perfil;
import com.miniMarket.miniMarket.model.Permiso;
import com.miniMarket.miniMarket.model.Usuario;
import com.miniMarket.miniMarket.repository.PerfilRepository;
import com.miniMarket.miniMarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner init(
            UsuarioRepository usuarioRepo,
            PerfilRepository perfilRepo,
            PasswordEncoder encoder
    ) {

        return args -> {

            // 🔹 1. Evitar duplicados
            if (usuarioRepo.count() > 0) {
                return;
            }

            // 🔹 2. Crear permisos (ADMIN TOTAL)
            Permiso permiso = new Permiso();
            permiso.setDashboard(true);
            permiso.setUsuarios(true);
            permiso.setPerfiles(true);
            permiso.setCategorias(true);
            permiso.setProductos(true);

            Perfil perfil = new Perfil();
            perfil.setNombre("ADMIN");
            perfil.setDescripcion("Administrador del sistema");
            perfil.setEstado(true);

//  relación OneToOne correcta
            perfil.setPermiso(permiso);
            permiso.setPerfil(perfil);

// guardar solo perfil ( guarda permiso)
            perfilRepo.save(perfil);

            // 5. Crear usuario ADMIN
            Usuario u = new Usuario();
            u.setNombre("Administrador");
            u.setUsername("admin");
            u.setEmail("admin@minimarket.com");
            //auqi borre la incritacion
            u.setPassword("admin123");
            u.setEstado(true);
            u.setPerfil(perfil);

            usuarioRepo.save(u);
        };
    }
}