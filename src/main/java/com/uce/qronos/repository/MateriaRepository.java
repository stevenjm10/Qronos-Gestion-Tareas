package com.uce.qronos.repository;

import com.uce.qronos.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MateriaRepository extends JpaRepository<Materia, Long> {
    
    // Lista todas las materias que dicta un docente específico
    // Spring Data es inteligente: entra a la entidad 'Materia', busca el objeto 'docente' y filtra por su 'id'
    List<Materia> findByDocente_Id(UUID docenteId);
    
    Optional<Materia> findByCodigo(String codigo);
}