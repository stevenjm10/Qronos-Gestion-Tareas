package com.uce.qronos.service;

import com.uce.qronos.model.Asistencia;
import com.uce.qronos.model.Materia;
import com.uce.qronos.model.SesionClase;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.AsistenciaRepository;
import com.uce.qronos.repository.MateriaRepository;
import com.uce.qronos.repository.SesionClaseRepository;
import com.uce.qronos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List; // <--- Importante para las listas
import java.util.UUID;

@Service
public class DocenteService {

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private SesionClaseRepository sesionClaseRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    /**
     * Paso 1: Crear Materia
     */
    public Materia crearMateria(String emailDocente, String nombreMateria, String codigo) {
        Usuario docente = usuarioRepository.findByEmail(emailDocente)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        Materia materia = new Materia();
        materia.setNombre(nombreMateria);
        materia.setCodigo(codigo);
        materia.setDocente(docente);
        
        return materiaRepository.save(materia);
    }

    /**
     * Paso 2: Iniciar Clase
     */
    @Transactional
    public SesionClase iniciarClase(Long materiaId) {
        Materia materia = materiaRepository.findById(materiaId)
                .orElseThrow(() -> new RuntimeException("Materia no encontrada"));

        SesionClase sesion = new SesionClase();
        sesion.setMateria(materia);
        sesion.setActivo(true); 
        
        return sesionClaseRepository.save(sesion);
    }

    /**
     * Paso 3: REGISTRAR ASISTENCIA (Escaneo QR)
     */
    @Transactional
    public Asistencia registrarEscaneo(Long sesionId, String qrContent) {
        // A. Validar sesión
        SesionClase sesion = sesionClaseRepository.findById(sesionId)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        if (!sesion.getActivo()) {
            throw new RuntimeException("Error: La sesión de clase ya finalizó.");
        }

        // B. Convertir QR a UUID
        UUID estudianteId;
        try {
            estudianteId = UUID.fromString(qrContent);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("QR inválido: El código escaneado no es válido.");
        }

        // C. Buscar al Estudiante
        Usuario estudiante = usuarioRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado."));

        // D. VALIDAR DUPLICADOS
        boolean yaExiste = asistenciaRepository.existsBySesion_IdAndEstudiante_Id(sesionId, estudianteId);
        
        if (yaExiste) {
            throw new RuntimeException("El estudiante ya tiene asistencia registrada en esta sesión.");
        }

        // E. Guardar la Asistencia (PRESENTE)
        Asistencia asistencia = new Asistencia();
        asistencia.setSesion(sesion);
        asistencia.setEstudiante(estudiante);
        asistencia.setEstado("PRESENTE");
        
        return asistenciaRepository.save(asistencia);
    }

    /**
     * Paso 4: FINALIZAR CLASE Y GENERAR FALTAS AUTOMÁTICAS
     * (Modificado para cumplir el requerimiento de persistencia de faltas)
     */
    @Transactional
    public void finalizarClase(Long sesionId) {
        // 1. Buscamos la sesión
        SesionClase sesion = sesionClaseRepository.findById(sesionId)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));
        
        // 2. Obtenemos la materia para saber quiénes deberían estar ahí
        Materia materia = sesion.getMateria();

        // 3. Obtenemos la lista oficial de inscritos (Usando el método nuevo del Repo)
        List<Usuario> inscritos = usuarioRepository.findByMateriasInscritas_Id(materia.getId());

        // 4. Recorremos la lista: Si no vino, le ponemos FALTA
        for (Usuario alumno : inscritos) {
            
            // Verificamos si ya tiene asistencia (Presente, Atraso, etc.)
            boolean tieneAsistencia = asistenciaRepository.existsBySesion_IdAndEstudiante_Id(sesionId, alumno.getId());

             if (!tieneAsistencia) {
                // Generamos la falta automática
                Asistencia falta = new Asistencia();
                falta.setSesion(sesion);
                falta.setEstudiante(alumno);
                falta.setEstado("FALTA"); 
                
                // CORRECCIÓN: Usamos el nombre exacto de tu modelo
                falta.setFechaRegistro(LocalDateTime.now());
                
                asistenciaRepository.save(falta);
            }
        }

        // 5. Cerramos la sesión oficialmente
        sesion.setActivo(false);
        sesion.setFechaFin(LocalDateTime.now());
        
        sesionClaseRepository.save(sesion);
    }
}