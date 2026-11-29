package com.uce.qronos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistorialAsistenciaResponse {
    private String nombreMateria; // Lo más importante para el historial
    private LocalDateTime fecha;
    private String estado;        // "PRESENTE", "ATRASO"
    private String nombreDocente; // Info extra útil para el alumno
}