package com.uce.qronos.service;

import com.uce.qronos.dto.AuthResponse;
import com.uce.qronos.dto.LoginRequest;
import com.uce.qronos.dto.RegisterRequest; // Asegúrate de tener este DTO
import com.uce.qronos.model.Rol;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.RolRepository;
import com.uce.qronos.repository.UsuarioRepository;
import com.uce.qronos.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;

    // --- LOGIN ---
    public AuthResponse login(LoginRequest request) {
        // 1. Validar credenciales (Spring Security)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. Buscar Usuario completo en BD
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 3. Generar Token
        String token = jwtService.generateToken(usuario);

        // 4. Retornar DTO con toda la info (Token + ID + Rol + Email)
        return new AuthResponse(
                token,
                usuario.getId(),
                usuario.getEmail(),
                usuario.getRol().getNombre() // "DOCENTE" o "ESTUDIANTE"
        );
    }

    // --- REGISTRO (Opcional, si quieres registro público) ---
    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya existe.");
        }
        
        // Asignamos rol por defecto (ej: ESTUDIANTE) o lo que venga en el request
        // Aquí asumo que el request trae el rol, si no, pon "ESTUDIANTE" fijo.
        String nombreRol = request.getRol() != null ? request.getRol().toUpperCase() : "ESTUDIANTE";
        
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new RuntimeException("Rol no válido."));

        Usuario user = new Usuario();
        user.setNombreCompleto(request.getNombre());
        user.setEmail(request.getEmail());
        user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
        user.setRol(rol);
        user.setActivo(true);

        Usuario guardado = usuarioRepository.save(user);
        String token = jwtService.generateToken(guardado);

        return new AuthResponse(
                token,
                guardado.getId(),
                guardado.getEmail(),
                guardado.getRol().getNombre()
        );
    }
}