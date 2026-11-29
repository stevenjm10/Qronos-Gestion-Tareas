package com.uce.qronos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AsistenciaResponse {
    // --- NUEVO CAMPO ID (Necesario para Editar/Borrar) ---
    private Long id; 
    
    private String estudianteNombre;
    private LocalDateTime horaRegistro;
    private String estado;
    private String mensaje;
    
    // --- CAMPOS PARA EL HISTORIAL ---
    private String nombreMateria;
    private String nombreDocente;
}