package com.uce.qronos.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class CrearMateriaRequest {
    private String nombre;
    private String codigo;
    private String descripcion;
    private UUID docenteId; // Recibimos el UUID del profesor
}