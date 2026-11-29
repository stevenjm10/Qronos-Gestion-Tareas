package com.uce.qronos.repository;

import com.uce.qronos.model.SesionClase;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SesionClaseRepository extends JpaRepository<SesionClase, Long> {
    
    // Busca sesiones activas (existente)
    // Nota: Cambié Integer a Long para coincidir con el tipo de ID estándar
    List<SesionClase> findByMateria_IdAndActivoTrue(Long materiaId);

    // --- NUEVO: Buscar historial ordenado por fecha descendente ---
    List<SesionClase> findByMateria_IdOrderByFechaInicioDesc(Long materiaId);
    List<SesionClase> findByMateria_Id(Long materiaId);
}

