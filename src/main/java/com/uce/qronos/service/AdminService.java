package com.uce.qronos.service;

import com.uce.qronos.model.Materia;
import com.uce.qronos.model.Rol;
import com.uce.qronos.model.SesionClase;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private RolRepository rolRepository;
    @Autowired private MateriaRepository materiaRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AsistenciaRepository asistenciaRepository;
    
    // NUEVO: Necesario para borrar sesiones al borrar materias
    @Autowired private SesionClaseRepository sesionClaseRepository; 

    // --- MÉTODOS DE CREACIÓN (INTACTOS) ---
    
    @Transactional
    public Usuario crearUsuario(String nombre, String email, String password, String nombreRol) {
        if (usuarioRepository.existsByEmail(email)) throw new RuntimeException("Email ya existe");
        Rol rol = rolRepository.findByNombre(nombreRol.toUpperCase()).orElseThrow();
        Usuario u = new Usuario();
        u.setNombreCompleto(nombre);
        u.setEmail(email);
        u.setPassword_hash(passwordEncoder.encode(password));
        u.setRol(rol);
        u.setActivo(true);
        return usuarioRepository.save(u);
    }

    @Transactional
    public Materia crearMateriaConDocente(String nombreMateria, String codigoMateria, String emailDocente) {
        Usuario docente = usuarioRepository.findByEmail(emailDocente)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
        if (!docente.getRol().getNombre().equals("DOCENTE")) throw new RuntimeException("Usuario no es docente");
        
        Materia m = new Materia();
        m.setNombre(nombreMateria);
        m.setCodigo(codigoMateria);
        m.setDocente(docente);
        return materiaRepository.save(m);
    }

    @Transactional
    public void inscribirEstudiante(String emailEstudiante, String codigoMateria) {
        Usuario est = usuarioRepository.findByEmail(emailEstudiante).orElseThrow();
        Materia mat = materiaRepository.findByCodigo(codigoMateria).orElseThrow();
        if(est.getMateriasInscritas().contains(mat)) {
             throw new RuntimeException("El estudiante ya está inscrito en esta materia.");
        }
        est.getMateriasInscritas().add(mat);
        usuarioRepository.save(est);
    }

    // --- NUEVO: INSCRIPCIÓN MASIVA ---
    @Transactional
    public void inscribirMasivo(Long materiaId, List<UUID> estudiantesIds) {
        // 1. Buscamos la materia
        Materia materia = materiaRepository.findById(materiaId)
                .orElseThrow(() -> new RuntimeException("Materia no encontrada"));

        // 2. Recorremos cada ID de estudiante
        for (UUID estId : estudiantesIds) {
            Usuario estudiante = usuarioRepository.findById(estId)
                    .orElseThrow(() -> new RuntimeException("Estudiante no encontrado: " + estId));

            // 3. Verificamos que sea ROL ESTUDIANTE
            if (estudiante.getRol().getNombre().equals("ESTUDIANTE")) {
                
                // 4. Solo lo inscribimos si NO está inscrito todavía (evitar duplicados)
                if (!estudiante.getMateriasInscritas().contains(materia)) {
                    estudiante.getMateriasInscritas().add(materia);
                    usuarioRepository.save(estudiante);
                }
            }
        }
    }
    
    public void actualizarUsuario(UUID id, String nombre, String email) {
        Usuario u = usuarioRepository.findById(id).orElseThrow();
        if(!u.getEmail().equals(email) && usuarioRepository.existsByEmail(email)){
             throw new RuntimeException("El email ya está en uso.");
        }
        u.setNombreCompleto(nombre);
        u.setEmail(email);
        usuarioRepository.save(u);
    }

    // --- AQUÍ EMPIEZA LA MAGIA DE BORRADO ---

    @Transactional
    public void eliminarUsuario(UUID id) { 
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String rol = u.getRol().getNombre();

        // CASO 1: ESTUDIANTE (Borrar historial e inscripciones)
        if (rol.equals("ESTUDIANTE")) {
            asistenciaRepository.deleteByEstudiante_Id(id);
            u.getMateriasInscritas().clear();
            usuarioRepository.save(u); 
            usuarioRepository.flush();
        }
        
        // CASO 2: DOCENTE (Borrar sus materias primero)
        else if (rol.equals("DOCENTE")) {
            // Buscamos todas las materias que dicta este profe
            List<Materia> materiasDelProfe = materiaRepository.findByDocente_Id(id);
            
            // Las borramos una por una (esto limpiará sesiones y asistencias también)
            for (Materia m : materiasDelProfe) {
                eliminarMateria(m.getId()); // Reutilizamos el método poderoso de abajo
            }
        }

        // Finalmente borramos al usuario
        usuarioRepository.deleteById(id);
    }

    @Transactional
    public void actualizarMateria(Long id, String nombre, String codigo, String emailDocente) {
        Materia m = materiaRepository.findById(id).orElseThrow(() -> new RuntimeException("Materia no encontrada"));
        
        if (!m.getDocente().getEmail().equals(emailDocente)) {
            Usuario nuevoDocente = usuarioRepository.findByEmail(emailDocente)
                    .orElseThrow(() -> new RuntimeException("Nuevo docente no encontrado"));
            if (!nuevoDocente.getRol().getNombre().equals("DOCENTE")) throw new RuntimeException("Email no es docente");
            m.setDocente(nuevoDocente);
        }
        m.setNombre(nombre);
        m.setCodigo(codigo);
        materiaRepository.save(m);
    }

    // --- MÉTODO PODEROSO: ELIMINAR MATERIA EN CASCADA ---
    @Transactional
    public void eliminarMateria(Long id) {
        if (!materiaRepository.existsById(id)) throw new RuntimeException("Materia no encontrada");
        
        Materia materia = materiaRepository.findById(id).get();

        // 1. DESINSCRIBIR ESTUDIANTES (Romper relación en tabla intermedia)
        // Buscamos a todos los alumnos inscritos en esta materia
        List<Usuario> alumnosInscritos = usuarioRepository.findByMateriasInscritas_Id(id);
        for (Usuario alumno : alumnosInscritos) {
            alumno.getMateriasInscritas().remove(materia); // Quitamos la materia de su lista
            usuarioRepository.save(alumno); // Guardamos para actualizar la tabla intermedia
        }

        // 2. BORRAR SESIONES DE CLASE Y SUS ASISTENCIAS
        List<SesionClase> sesiones = sesionClaseRepository.findByMateria_Id(id);
        for (SesionClase sesion : sesiones) {
            // Primero borramos las asistencias de esa sesión
            asistenciaRepository.deleteBySesion_Id(sesion.getId());
            // Luego borramos la sesión
            sesionClaseRepository.delete(sesion);
        }

        // 3. FINALMENTE BORRAR LA MATERIA
        materiaRepository.deleteById(id);
    }
}