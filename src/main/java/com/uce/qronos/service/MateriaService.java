package com.uce.qronos.service;

import com.uce.qronos.dto.CrearMateriaRequest;
import com.uce.qronos.model.Materia;
import com.uce.qronos.model.Usuario;
import com.uce.qronos.repository.MateriaRepository;
import com.uce.qronos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MateriaService {

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // 1. CREAR UNA NUEVA MATERIA
    public Materia crearMateria(CrearMateriaRequest request) {
        // A. Validar que el profesor exista
        Usuario docente = usuarioRepository.findById(request.getDocenteId())
                .orElseThrow(() -> new RuntimeException("Error: Docente no encontrado."));

        // B. Validar Rol (Opcional, pero recomendado)
        if (!docente.getRol().getNombre().equals("DOCENTE")) {
            throw new RuntimeException("Error: El usuario asignado no es un docente.");
        }

        // C. Guardar Materia
        Materia materia = new Materia();
        materia.setNombre(request.getNombre());
        materia.setCodigo(request.getCodigo());
        materia.setDescripcion(request.getDescripcion());
        materia.setDocente(docente); // Asignamos la relación 1:N

        return materiaRepository.save(materia);
    }

    // 2. LISTAR MATERIAS DE UN PROFESOR
    // ¡Aquí usamos el método que creaste en el repositorio!
    public List<Materia> obtenerMateriasPorDocente(UUID docenteId) {
        return materiaRepository.findByDocente_Id(docenteId);
    }

    // 3. INSCRIBIR ESTUDIANTE (Relación N:M)
    @Transactional
    public void inscribirEstudiante(Long materiaId, UUID estudianteId) {
        // A. Buscar entidades
        Materia materia = materiaRepository.findById(materiaId)
                .orElseThrow(() -> new RuntimeException("Materia no encontrada"));

        Usuario estudiante = usuarioRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        // B. Validar Rol
        if (!estudiante.getRol().getNombre().equals("ESTUDIANTE")) {
            throw new RuntimeException("Error: Solo los estudiantes pueden inscribirse.");
        }

        // C. Actualizar la relación (Lado propietario: Usuario)
        // Ojo: getMateriasInscritas() debe coincidir con tu getter en Usuario.java
        estudiante.getMateriasInscritas().add(materia);
        
        usuarioRepository.save(estudiante);
    }
}