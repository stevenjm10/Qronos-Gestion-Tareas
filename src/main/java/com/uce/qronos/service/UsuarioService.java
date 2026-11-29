package com.uce.qronos.service;

import com.uce.qronos.dto.RegisterRequest;
import com.uce.qronos.model.Rol;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.RolRepository;
import com.uce.qronos.repository.UsuarioRepository;
import com.uce.qronos.util.QRCodeGenerator; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    // --- 1. REGISTRO ADMINISTRATIVO ---
    public Usuario registrarDesdeAdmin(RegisterRequest request) {
        String nombreRol = request.getRol().toUpperCase();
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new RuntimeException("Error: El rol '" + nombreRol + "' no existe."));

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(request.getNombre());
        usuario.setEmail(request.getEmail());
        usuario.setPassword_hash(request.getPassword()); 
        usuario.setRol(rol);
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    // --- 2. GENERAR QR DE IDENTIDAD (DINÁMICO) ---
    public byte[] generarQRIdentidad(UUID userId) {
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // CAMBIO CLAVE: Agregamos el tiempo actual al QR
        // Formato: "UUID;TIEMPO_EN_MILISEGUNDOS"
        String contenidoQR = usuario.getId().toString() + ";" + System.currentTimeMillis();

        try {
            return QRCodeGenerator.generarQR(contenidoQR, 300, 300);
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el QR del usuario", e);
        }
    }
}