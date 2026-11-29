package com.uce.qronos.controller;

import com.uce.qronos.dto.AsistenciaRequest;
import com.uce.qronos.dto.AsistenciaResponse;
import com.uce.qronos.service.AsistenciaService;
import com.uce.qronos.model.Asistencia;
import com.uce.qronos.repository.AsistenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/docente/asistencia")
public class AsistenciaController {

    @Autowired
    private AsistenciaService asistenciaService;
    
    @Autowired
    private AsistenciaRepository asistenciaRepository;

    // RF-04: Registrar Asistencia (Escanear QR)
    @PostMapping("/registrar")
    public ResponseEntity<AsistenciaResponse> registrarAsistencia(@RequestBody AsistenciaRequest request) {
        AsistenciaResponse response = asistenciaService.registrarAsistencia(request);
        return ResponseEntity.ok(response);
    }
    
    // RF-05: Ver lista en tiempo real (MODIFICADO PARA INCLUIR ID)
    @GetMapping("/sesion/{sesionId}")
    public ResponseEntity<List<AsistenciaResponse>> verListaAsistencia(@PathVariable Long sesionId) {
        
        List<AsistenciaResponse> lista = asistenciaRepository.findBySesion_Id(sesionId)
                .stream()
                .map(asistencia -> new AsistenciaResponse(
                        // 1. AQUI AGREGAMOS EL ID
                        asistencia.getId(),
                        // 2. El resto sigue igual
                        asistencia.getEstudiante().getNombreCompleto(),
                        asistencia.getFechaRegistro(),
                        asistencia.getEstado(),
                        "Confirmado",
                        asistencia.getSesion().getMateria().getNombre(),
                        asistencia.getSesion().getMateria().getDocente().getNombreCompleto()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/sesion/{sesionId}/exportar")
    public ResponseEntity<byte[]> exportarAsistenciaCsv(@PathVariable Long sesionId) {
        try {
            List<Asistencia> asistencias = asistenciaRepository.findBySesion_Id(sesionId);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PrintWriter writer = new PrintWriter(out);

            writer.println("ID Estudiante,Nombre Completo,Email,Hora Registro,Estado");

            for (Asistencia a : asistencias) {
                writer.printf("%s,%s,%s,%s,%s%n",
                        a.getEstudiante().getId(),
                        a.getEstudiante().getNombreCompleto(),
                        a.getEstudiante().getEmail(),
                        a.getFechaRegistro().toString(),
                        a.getEstado()
                );
            }
            writer.flush();

            byte[] csvContent = out.toByteArray();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "asistencia_sesion_" + sesionId + ".csv");

            return ResponseEntity.ok().headers(headers).body(csvContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // --- GESTIÓN MANUAL ---

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarAsistencia(@PathVariable Long id) {
        if (!asistenciaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        asistenciaRepository.deleteById(id);
        return ResponseEntity.ok().body("{\"mensaje\": \"Asistencia eliminada correctamente\"}");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEstadoAsistencia(
            @PathVariable Long id, 
            @RequestParam String nuevoEstado) { 
        
        Asistencia asistencia = asistenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        asistencia.setEstado(nuevoEstado.toUpperCase());
        asistenciaRepository.save(asistencia);
        
        return ResponseEntity.ok().body("{\"mensaje\": \"Estado actualizado\"}");
    }
}