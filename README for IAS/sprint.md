# Sprint · Aplicación para un vestible

**Objetivo:** confirmar una actividad desde Wear OS, conservarla sin conexión y demostrar el registro de un aviso real de Práctica 7 con su cuenta destinataria.

| Historia seleccionada | Criterio de aceptación | Prioridad | Estimación | Estado | Iteración |
| --- | --- | --- | --- | --- | --- |
| Como usuario, quiero confirmar una actividad desde el reloj. | El reloj guarda la acción, la muestra después de reabrir y permite navegar con corona o tacto. | Alta | 3 | Verificada en AVD | Práctica 9 |
| Como usuario del teléfono, quiero consultar cuándo se confirmó. | El móvil muestra origen, fecha, estado y sincronización, con guinda y azul en claro y oscuro. | Alta | 3 | Verificada en AVD | Práctica 9 |
| Como destinatario, quiero confirmar un aviso de P7 en el reloj. | El móvil sincroniza por cada cuenta y P7 rechaza un aviso ajeno. Los reintentos no duplican confirmaciones. | Alta | 5 | Verificada con la API de P7 | Práctica 9 |
| Como autor, quiero repetir la demo desde un clon. | Los pasos reproducibles, la matriz de pruebas y la evidencia quedan en el repositorio. | Media | 2 | Documentada | Práctica 9 |

El [tablero de GitHub Projects](https://github.com/users/LuisRan/projects/1) contiene las historias, sus criterios de aceptación y los issues de [P9](https://github.com/LuisRan/p9/issues/3) y [P7](https://github.com/LuisRan/p7/issues/5).

Los puntos expresan complejidad relativa del equipo. En la revisión del incremento se probó la recuperación después de cerrar el reloj sin red y después de detener la API de P7. Los resultados y capturas están en la [matriz de pruebas](../evidence/README.md). Como mejora de retrospectiva, conservar una prueba de pérdida de conexión antes de publicar cada cambio de sincronización. Los PRs identifican el alcance de implementación de [P9](https://github.com/LuisRan/p9/pull/4) y [P7](https://github.com/LuisRan/p7/pull/6). La revisión de otra persona y la defensa corresponden al equipo.
