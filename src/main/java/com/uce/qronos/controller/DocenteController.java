package com.uce.qronos.controller;

import com.uce.qronos.model.Materia;
import com.uce.qronos.model.SesionClase;
import com.uce.qronos.service.DocenteService;
import com.uce.qronos.repository.UsuarioRepository;
import com.uce.qronos.repository.MateriaRepository;
import com.uce.qronos.repository.SesionClaseRepository; // <--- Importante
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/docente")
public class DocenteController {

    @Autowired
    private DocenteService docenteService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MateriaRepository materiaRepository;
    
    @Autowired
    private SesionClaseRepository sesionClaseRepository; // <--- Inyección del repo

    // 1. Crear Materia
    @PostMapping("/materias")
    public ResponseEntity<?> crearMateria(@RequestBody MateriaDto request, Authentication auth) {
        try {
            String emailDocente = auth.getName();
            Materia nuevaMateria = docenteService.crearMateria(emailDocente, request.getNombre(), request.getCodigo());
            return ResponseEntity.ok(nuevaMateria);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. Iniciar Clase
    @PostMapping("/sesiones/iniciar")
    public ResponseEntity<?> iniciarClase(@RequestParam Long materiaId) {
        try {
            SesionClase sesion = docenteService.iniciarClase(materiaId);
            return ResponseEntity.ok(sesion);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 3. Finalizar Clase
    @PostMapping("/sesiones/finalizar")
    public ResponseEntity<?> finalizarClase(@RequestParam Long sesionId) {
        try {
            docenteService.finalizarClase(sesionId);
            return ResponseEntity.ok("Clase finalizada correctamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 4. Obtener Mis Materias (Dropdown)
    @GetMapping("/mis-materias")
    public ResponseEntity<?> obtenerMisMaterias(Authentication auth) {
        String email = auth.getName();
        com.uce.qronos.model.Usuario docente = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        List<Materia> materias = materiaRepository.findByDocente_Id(docente.getId());

        List<Map<String, Object>> listaSimplificada = materias.stream()
            .map(materia -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", materia.getId());
                dto.put("nombre", materia.getNombre());
                dto.put("codigo", materia.getCodigo());
                return dto;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(listaSimplificada);
    }

    // --- NUEVO ENDPOINT: HISTORIAL DE SESIONES ---
    @GetMapping("/sesiones/historial")
    public ResponseEntity<?> obtenerHistorialSesiones(@RequestParam Long materiaId) {
        List<Map<String, Object>> sesiones = sesionClaseRepository.findByMateria_IdOrderByFechaInicioDesc(materiaId)
            .stream()
            .map(sesion -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", sesion.getId());
                // Formateamos la fecha (quitamos la 'T' y los segundos sobrantes)
                dto.put("fecha", sesion.getFechaInicio().toString().replace("T", " ").substring(0, 16));
                dto.put("activo", sesion.getActivo());
                return dto;
            })
            .collect(Collectors.toList());
            
        return ResponseEntity.ok(sesiones);
    }
}

@Data
class MateriaDto {
    private String nombre;
    private String codigo;
}