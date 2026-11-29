package com.uce.qronos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.UUID;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;       // JWT para autenticación
    private UUID userId;        // ID del usuario (útil para consultas)
    private String email;
    private String role;        // 'DOCENTE' o 'ESTUDIANTE'
}