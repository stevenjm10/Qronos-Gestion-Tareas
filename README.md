# Qronos 2.0

Sistema de registro de asistencia universitaria con Código QR, construido con Spring Boot.

- **Estudiante:** muestra su Código QR personal, que se renueva cada 15 segundos.
- **Docente:** inicia una sesión de clase, escanea los Códigos QR y cierra la sesión (los inscritos sin registro quedan con FALTA).
- **Administrador:** gestiona usuarios, materias e inscripciones.

## Tecnologías

Java 17 · Spring Boot · Spring Security con JWT · Spring Data JPA · PostgreSQL · ZXing · html5-qrcode

## Ejecución local

```bash
# 1. Crear la base de datos "Qronos" en PostgreSQL
# 2. Definir la contraseña de la base de datos
export DB_PASSWORD=tu_contraseña        # Windows PowerShell: $env:DB_PASSWORD="tu_contraseña"
# 3. Levantar la aplicación
./mvnw spring-boot:run                  # Windows: mvnw.cmd spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Estructura

```
src/main/java/com/uce/qronos
├── controller   # Endpoints REST por rol (Admin, Docente, Estudiante, Auth, Asistencia)
├── dto          # Objetos de petición y respuesta
├── model        # Entidades: Usuario, Rol, Materia, SesionClase, Asistencia
├── repository   # Repositorios JPA
├── security     # JWT, filtro de autenticación y configuración de Spring Security
├── service      # Reglas de negocio
└── util         # Generación del Código QR
```

## Gestión de tareas

El trabajo se gestiona en este repositorio con **GitHub Issues**, **etiquetas**, **hitos (milestones)** y un tablero de **GitHub Projects**, siguiendo el mismo backlog que el equipo llevó en Jira y YouTrack.

| Concepto en Jira | Equivalente en GitHub |
|---|---|
| Incidencia (tarea, historia, error) | Issue |
| Tipo de incidencia / prioridad | Etiquetas (`tipo:historia`, `tipo:error`, `prioridad:alta`, …) |
| Sprint / versión | Milestone |
| Tablero Kanban | GitHub Projects (Por hacer · En progreso · Hecho) |
| Responsable | Assignee |
| Enlace commit ↔ incidencia | `Closes #N` en el commit o pull request |

Flujo de trabajo:

1. Se crea un issue con su descripción y criterios de aceptación.
2. Se abre una rama `feature/<número>-<descripción>` o `fix/<número>-<descripción>`.
3. Los commits siguen Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`).
4. Se abre un pull request con `Closes #N`; al fusionarlo, GitHub cierra el issue automáticamente.

## Equipo — Grupo 3

Isis Altamirano · David Chalán · Julián Guevara · Steven Morales
