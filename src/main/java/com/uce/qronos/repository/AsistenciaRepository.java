package com.uce.qronos.repository;

import com.uce.qronos.model.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    // 1. Para el DOCENTE: Ver quiénes están presentes en una sesión específica (RF-05)
    List<Asistencia> findBySesion_Id(Long sesionId);

    // 2. Para el ESTUDIANTE: Ver su propio historial de asistencias (RF-05)
    // Ordenado por fecha para ver las más recientes primero
    List<Asistencia> findByEstudiante_IdOrderByFechaRegistroDesc(UUID estudianteId);

    // 3. VALIDACIÓN: Verificar si el estudiante ya marcó asistencia en esta sesión
    // Esto previene que un alumno escanee el QR dos veces por error
    boolean existsBySesion_IdAndEstudiante_Id(Long sesionId, UUID estudianteId);
    void deleteByEstudiante_Id(UUID estudianteId);
    void deleteBySesion_Id(Long sesionId);
}