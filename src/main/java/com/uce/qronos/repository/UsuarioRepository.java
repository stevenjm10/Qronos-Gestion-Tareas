package com.uce.qronos.repository;

import com.uce.qronos.model.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    
    // Método vital para el Login: buscar usuario por correo
    Optional<Usuario> findByEmail(String email);

    // Para validar que no se registre el mismo correo dos veces
    boolean existsByEmail(String email);
    List<Usuario> findByMateriasInscritas_Id(Long materiaId);
}