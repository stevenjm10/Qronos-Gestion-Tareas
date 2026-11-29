package com.uce.qronos.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "materias")
@Data
@NoArgsConstructor
public class Materia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // <--- CORREGIDO: Antes decía "materia_id"
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "codigo", unique = true, length = 20) // <--- CORREGIDO: Antes decía "codigo_materia"
    private String codigo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // --- RELACIONES ---

    // 1. DOCENTE (Muchos a Uno)
    @ManyToOne
    @JoinColumn(name = "docente_id", nullable = false)
    private Usuario docente; 

    // 2. ESTUDIANTES (Muchos a Muchos)
    @ManyToMany(mappedBy = "materiasInscritas") 
    private List<Usuario> estudiantes;
}

