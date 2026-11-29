package com.uce.qronos.controller;

import com.uce.qronos.dto.AsistenciaResponse;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.AsistenciaRepository;
import com.uce.qronos.repository.UsuarioRepository;
import com.uce.qronos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // Importante
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/estudiante")
public class EstudianteController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    // RF-02: Ver mi Código QR
    @GetMapping(value = "/mi-qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] obtenerMiQR(Authentication authentication) {
        String email = authentication.getName();
        Usuario estudiante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        return usuarioService.generarQRIdentidad(estudiante.getId());
    }

    // NUEVO: Obtener las materias donde el estudiante está inscrito (Para el dropdown)
    @GetMapping("/mis-materias")
    public ResponseEntity<?> misMaterias(Authentication auth) {
        String email = auth.getName();
        Usuario estudiante = usuarioRepository.findByEmail(email).orElseThrow();
        
        List<Map<String, Object>> lista = estudiante.getMateriasInscritas().stream()
            .map(m -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", m.getId());
                map.put("nombre", m.getNombre());
                map.put("codigo", m.getCodigo());
                return map;
            })
            .collect(Collectors.toList());
            
        return ResponseEntity.ok(lista);
    }

    // RF-05: Historial de Asistencias (AHORA CON FILTRO OPCIONAL)
    @GetMapping("/historial")
    public ResponseEntity<List<AsistenciaResponse>> verMiHistorial(
            Authentication authentication, 
            @RequestParam(required = false) Long materiaId) { // Parametro opcional
        
        String email = authentication.getName();
        Usuario estudiante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        // 1. Obtenemos todas
        var streamAsistencias = asistenciaRepository.findByEstudiante_IdOrderByFechaRegistroDesc(estudiante.getId())
                .stream();

        // 2. Si hay filtro de materia, aplicamos el filtro
        if (materiaId != null) {
            streamAsistencias = streamAsistencias.filter(a -> a.getSesion().getMateria().getId().equals(materiaId));
        }

        // 3. Convertimos a DTO
        List<AsistenciaResponse> historial = streamAsistencias
                .map(asistencia -> new AsistenciaResponse(
                        asistencia.getId(),
                        asistencia.getEstudiante().getNombreCompleto(),
                        asistencia.getFechaRegistro(),
                        asistencia.getEstado(),
                        "Historial",
                        asistencia.getSesion().getMateria().getNombre(), 
                        asistencia.getSesion().getMateria().getDocente().getNombreCompleto() 
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(historial);
    }
}