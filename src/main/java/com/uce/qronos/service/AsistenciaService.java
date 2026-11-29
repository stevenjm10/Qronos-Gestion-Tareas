package com.uce.qronos.service;

import com.uce.qronos.dto.AsistenciaRequest;
import com.uce.qronos.dto.AsistenciaResponse;
import com.uce.qronos.model.Asistencia;
import com.uce.qronos.model.SesionClase;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.AsistenciaRepository;
import com.uce.qronos.repository.SesionClaseRepository;
import com.uce.qronos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AsistenciaService {

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private SesionClaseRepository sesionClaseRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public AsistenciaResponse registrarAsistencia(AsistenciaRequest request) {
        
        // 1. Validar Sesión
        SesionClase sesion = sesionClaseRepository.findById(request.getSesionId())
                .orElseThrow(() -> new RuntimeException("Error: La sesión de clase no fue encontrada."));

        if (!sesion.getActivo()) {
            throw new RuntimeException("Error: La toma de asistencia ha finalizado.");
        }

        // 2. PARSEAR QR (Separar ID y Tiempo)
        UUID estudianteId;
        long timestampQR = 0;
        
        try {
            String qrRaw = request.getQrContent();
            if (qrRaw.contains(";")) {
                String[] partes = qrRaw.split(";");
                estudianteId = UUID.fromString(partes[0]);
                timestampQR = Long.parseLong(partes[1]);
            } else {
                 throw new RuntimeException("Formato de QR inválido (Falta timestamp).");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error: El código QR no es válido.");
        }

        // 3. Buscar Estudiante
        Usuario estudiante = usuarioRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Error: Estudiante no encontrado."));

        // 4. VALIDACIÓN DE TIEMPO
        long ahora = System.currentTimeMillis();
        long diferencia = ahora - timestampQR;
        
        if (diferencia > 30000) { // 30 segundos
            return new AsistenciaResponse(
                null, // ID nulo porque no se guardó nada
                estudiante.getNombreCompleto(),
                LocalDateTime.now(),
                "EXPIRADO", 
                "El código QR ha caducado. Genere uno nuevo.",
                sesion.getMateria().getNombre(),
                sesion.getMateria().getDocente().getNombreCompleto()
            );
        }

        // 5. VERIFICAR DUPLICADOS
        boolean yaRegistrado = asistenciaRepository.existsBySesion_IdAndEstudiante_Id(sesion.getId(), estudiante.getId());
        
        if (yaRegistrado) {
            return new AsistenciaResponse(
                null, // ID nulo porque no creamos uno nuevo
                estudiante.getNombreCompleto(),
                LocalDateTime.now(),
                "DUPLICADO", 
                "El estudiante ya está en lista.",
                sesion.getMateria().getNombre(),
                sesion.getMateria().getDocente().getNombreCompleto()
            );
        }

        // 6. GUARDAR
        Asistencia asistencia = new Asistencia();
        asistencia.setSesion(sesion);
        asistencia.setEstudiante(estudiante);
        asistencia.setEstado("PRESENTE");
        
        Asistencia guardada = asistenciaRepository.save(asistencia);

        return new AsistenciaResponse(
            guardada.getId(), // <--- 1. NUEVO: Aquí enviamos el ID real de la base de datos
            guardada.getEstudiante().getNombreCompleto(),
            guardada.getFechaRegistro(),
            "PRESENTE", 
            "Asistencia registrada.",
            sesion.getMateria().getNombre(),
            sesion.getMateria().getDocente().getNombreCompleto()
        );
    }
}