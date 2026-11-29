package com.uce.qronos.controller;

import com.uce.qronos.dto.RegisterRequest; 
import com.uce.qronos.service.AdminService;
import com.uce.qronos.repository.UsuarioRepository;
import com.uce.qronos.repository.MateriaRepository;
import com.uce.qronos.model.Materia;
import com.uce.qronos.model.Usuario; // Importante
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private AdminService adminService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private MateriaRepository materiaRepository;

    // --- POSTS (CREAR) ---
    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@RequestBody RegisterRequest r) {
        try { adminService.crearUsuario(r.getNombre(), r.getEmail(), r.getPassword(), r.getRol()); return ResponseEntity.ok("Ok"); } 
        catch (Exception e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }
    @PostMapping("/materias")
    public ResponseEntity<?> crearMateria(@RequestBody MateriaAdminDto r) {
        try { adminService.crearMateriaConDocente(r.getNombreMateria(), r.getCodigoMateria(), r.getEmailDocente()); return ResponseEntity.ok("Ok"); } 
        catch (Exception e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }
    @PostMapping("/inscripciones")
    public ResponseEntity<?> inscribir(@RequestBody InscripcionDto r) {
        try { adminService.inscribirEstudiante(r.getEmailEstudiante(), r.getCodigoMateria()); return ResponseEntity.ok("Ok"); } 
        catch (Exception e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    // --- NUEVO: INSCRIPCIÓN MASIVA ---
    @PostMapping("/inscripciones/masiva")
    public ResponseEntity<?> inscribirMasivo(@RequestBody InscripcionMasivaDTO dto) {
        try {
            adminService.inscribirMasivo(dto.getMateriaId(), dto.getEstudiantesIds());
            return ResponseEntity.ok(Map.of("mensaje", "Inscripciones procesadas correctamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // --- GESTIÓN USUARIOS (GET, PUT, DELETE) ---
    @GetMapping("/usuarios")
    public ResponseEntity<?> listarPorRol(@RequestParam String rol) {
        List<Map<String, Object>> lista = usuarioRepository.findAll().stream()
            .filter(u -> u.getRol().getNombre().equalsIgnoreCase(rol))
            .map(u -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", u.getId());
                dto.put("nombre", u.getNombreCompleto());
                dto.put("email", u.getEmail());
                String info = "-";
                if (rol.equalsIgnoreCase("DOCENTE")) {
                    List<Materia> ms = materiaRepository.findByDocente_Id(u.getId());
                    info = ms.isEmpty() ? "Sin asignar" : ms.stream().map(Materia::getNombre).collect(Collectors.joining(", "));
                } else if (rol.equalsIgnoreCase("ESTUDIANTE")) {
                     if (u.getMateriasInscritas() != null) 
                        info = u.getMateriasInscritas().stream().map(Materia::getNombre).collect(Collectors.joining(", "));
                }
                dto.put("info", info);
                return dto;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }
    
    // Endpoint auxiliar para la tabla masiva (solo devuelve lista limpia de estudiantes)
    @GetMapping("/usuarios/estudiantes")
    public List<Map<String, Object>> listarSoloEstudiantes() {
         return usuarioRepository.findAll().stream()
            .filter(u -> u.getRol().getNombre().equalsIgnoreCase("ESTUDIANTE"))
            .map(u -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", u.getId());
                dto.put("nombreCompleto", u.getNombreCompleto());
                dto.put("email", u.getEmail());
                return dto;
            }).collect(Collectors.toList());
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<?> actualizarUsr(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        try { adminService.actualizarUsuario(id, body.get("nombre"), body.get("email")); return ResponseEntity.ok("Ok"); } 
        catch (Exception e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> eliminarUsr(@PathVariable UUID id) {
        try { adminService.eliminarUsuario(id); return ResponseEntity.ok("Ok"); } 
        catch (Exception e) { return ResponseEntity.badRequest().body("No se puede eliminar (tiene datos asociados)."); }
    }

    // --- GESTIÓN MATERIAS (GET, PUT, DELETE) ---

    @GetMapping("/materias")
    public ResponseEntity<?> listarMaterias() {
        List<Map<String, Object>> lista = materiaRepository.findAll().stream()
            .map(m -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", m.getId());
                dto.put("nombre", m.getNombre());
                dto.put("codigo", m.getCodigo());
                dto.put("docente", m.getDocente().getNombreCompleto());
                dto.put("emailDocente", m.getDocente().getEmail()); // Necesario para editar
                return dto;
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/materias/{id}")
    public ResponseEntity<?> actualizarMat(@PathVariable Long id, @RequestBody MateriaAdminDto body) {
        try {
            adminService.actualizarMateria(id, body.getNombreMateria(), body.getCodigoMateria(), body.getEmailDocente());
            return ResponseEntity.ok("Materia actualizada.");
        } catch (Exception e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    @DeleteMapping("/materias/{id}")
    public ResponseEntity<?> eliminarMat(@PathVariable Long id) {
        try {
            adminService.eliminarMateria(id);
            return ResponseEntity.ok("Materia eliminada.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("No se puede eliminar (tiene alumnos o asistencias).");
        }
    }
}

// DTOs
@Data class MateriaAdminDto { private String nombreMateria; private String codigoMateria; private String emailDocente; }
@Data class InscripcionDto { private String emailEstudiante; private String codigoMateria; }
@Data class InscripcionMasivaDTO { private Long materiaId; private List<UUID> estudiantesIds; }