package com.uce.qronos.dto;

import lombok.Data;

@Data
public class AsistenciaRequest {
    private Long sesionId;      // ID de la clase que se está dictando
    private String qrContent;   // El UUID del estudiante leído desde el QR
}
