package com.uce.qronos;

import com.uce.qronos.model.Rol;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.RolRepository;
import com.uce.qronos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@SpringBootApplication
public class QronosApplication {

    public static void main(String[] args) {
        SpringApplication.run(QronosApplication.class, args);
    }

    // ESTE BLOQUE SE EJECUTA SIEMPRE AL INICIAR LA APP
    @Bean
    CommandLineRunner init(UsuarioRepository usuarioRepository, 
                           RolRepository rolRepository, 
                           PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("---------- INICIANDO CARGA DE DATOS SEGUROS ----------");

            // 1. Asegurar que existan los Roles
            crearRolSiNoExiste(rolRepository, "ADMIN");
            crearRolSiNoExiste(rolRepository, "DOCENTE");
            crearRolSiNoExiste(rolRepository, "ESTUDIANTE");

            // 2. Crear o Actualizar el USUARIO ADMIN
            // Email: admin@uce.edu.ec  |  Pass: 123
            Optional<Usuario> adminOpt = usuarioRepository.findByEmail("admin@uce.edu.ec");
            
            Usuario admin;
            if (adminOpt.isPresent()) {
                admin = adminOpt.get();
                System.out.println("-> Usuario Admin encontrado. Actualizando contraseña...");
            } else {
                admin = new Usuario();
                admin.setNombreCompleto("Super Administrador");
                admin.setEmail("admin@uce.edu.ec");
                admin.setActivo(true);
                System.out.println("-> Creando nuevo Usuario Admin...");
            }

            // Asignamos el Rol ADMIN
            Rol rolAdmin = rolRepository.findByNombre("ADMIN").orElseThrow();
            admin.setRol(rolAdmin);

            // ENCRIPTAMOS LA CONTRASEÑA "123" CON LA CONFIGURACIÓN REAL DE LA APP
            admin.setPassword_hash(passwordEncoder.encode("123")); 

            usuarioRepository.save(admin);
            System.out.println("✅ ÉXITO: Usuario 'admin@uce.edu.ec' configurado con clave '123'");
            System.out.println("------------------------------------------------------");
        };
    }

    private void crearRolSiNoExiste(RolRepository repo, String nombre) {
        if (repo.findByNombre(nombre).isEmpty()) {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            repo.save(rol);
        }
    }
}