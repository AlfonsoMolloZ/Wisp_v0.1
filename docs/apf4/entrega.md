# Wisp: guía operativa de entrega final

## Responsabilidades para dos integrantes

| Integrante | Antes de la presentación | Durante la presentación |
|---|---|---|
| Hussein | Implementar correcciones, pruebas, linter, commits, rama e Issues; preparar PR, documentar evidencia técnica | Crear el Issue de demostración, actualizar el tablero, trabajar en feature/demo, commit, push y PR |
| Compañero | Revisar PR y realizar merge, confirmar secretos de Actions, Docker Hub y Render/Aiven; consolidar informe con diagramas y mockups | Revisar y aprobar PR, fusionar y mostrar ejecución de CI/CD y la nueva versión pública |

La consigna del proyecto enumera tres roles para la simulación; al ser dos,
el segundo integrante combina revisión/merge y DevOps. Confirmar esta adaptación
con el docente antes de exponer. No simular un tercer integrante.

## Enlaces

- Repositorio: https://github.com/AlfonsoMolloZ/Wisp_v0.1
- Issues: https://github.com/AlfonsoMolloZ/Wisp_v0.1/issues
- Pull Requests: https://github.com/AlfonsoMolloZ/Wisp_v0.1/pulls
- Actions: https://github.com/AlfonsoMolloZ/Wisp_v0.1/actions
- Tablero: https://github.com/users/AlfonsoMolloZ/projects/3
- Docker Hub: https://hub.docker.com/r/alfonso02mz/wisp-app
- Aplicación: https://wisp-app-latest.onrender.com
- Revisión de aplicación: https://wisp-app-latest.onrender.com/version (requiere el nuevo despliegue)

No publicar contraseñas, tokens, Deploy Hook ni capturas que los muestren.

## Evidencias por competencia (a–m)

| Competencia | Evidencia que debe recopilarse |
|---|---|
| a. Branching y commits | git log --oneline --graph --all y vista Commits de GitHub |
| b. Ramificación/fusión | Rama feature o fix, PR a main, estrategia de merge |
| c. Control de versiones en nube | Repositorio GitHub público y enlace |
| d. Colaboración | Commits con autor real, asignaciones y revisión del otro integrante |
| e. Pull Requests y conflictos | PR #23/#24 y resolución existente; demostrar el nuevo PR sin inventar conflicto |
| f. Herramientas de colaboración | Comentarios de revisión y enlaces a PR |
| g. Gestión de actividades | Issue y movimiento real en tablero |
| h. Gestión de proyectos | Vista Scrum con estados, responsables y pendientes |
| i. Incidencias | Issue con problema, criterios de aceptación, PR vinculado y cierre real |
| j. CI | Checkstyle, Maven verify y reportes XML de las pruebas en Actions |
| k. CD | Publicación de imagen latest y sha-..., ejecución de deploy hook |
| l. Cloud | Render operativo, enlace público y conexión Aiven verificada |
| m. Docker | Dockerfile multi-stage, Compose, build, tags de la imagen |

La evidencia debe provenir del estado real de GitHub, CI y Render. No usar
un estado de éxito hasta verificarlo. Los reportes del job Tests se conservan
como artefactos de Actions durante 30 días (cuando existan).

## Ensayo de 15 minutos

| Minutos | Responsable | Acción |
|---|---|---|
| 0–2 | Hussein | Mostrar Wisp, módulos y arquitectura |
| 2–5 | Hussein | Crear Issue de ajuste visual (por ejemplo, texto auxiliar del dashboard), mover a In progress, crear feature/demo, editar, commit, push y PR |
| 5–8 | Compañero | Revisar diff, CI y criterios; aprobar con comentario técnico real; merge a main |
| 8–13 | Compañero | Mostrar CI, resultados de calidad, publicación Docker, Render y confirmación de revisión |
| 13–15 | Ambos | Mostrar ajuste en URL pública, cerrar Issue/actualizar tablero y conclusiones |

No crear feature/demo antes del examen si el docente espera verlo en directo.
Practicar en una rama diferente y cerrar sus incidencias de forma real.
Medir la latencia de Render en un ensayo: si excede el tiempo disponible,
consultar al docente la forma de presentar la ejecución en progreso y mostrar
evidencia de un despliegue anterior como respaldo (sin afirmar que es el nuevo).
No hacer cambios de datos ni esquemas durante la sustentación.

## Antes de fusionar los cambios

- Ejecutar Maven verify y comprobar los informes.
- Verificar que los secrets existentes estén configurados, sin imprimirlos.
- Revisar duplicados de pagos y respaldar la base según pagos-migracion.md.
- Confirmar que Render utiliza una imagen Docker compatible con el tag SHA.
- Comprobar login y módulos con datos de prueba.
- Confirmar que /version devuelve exactamente el SHA de main tras el despliegue.
- Asegurar que el informe refleje los cambios que realmente estén integrados.
