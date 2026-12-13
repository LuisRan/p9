**QA en Pull Requests** 

Seguimiento en repositorios y automatización para  desarrollo móvil 

DAMN · Unidad I · Semestre 2027-1 

![][image1]**Presenta: M. en C. Gabriel Hurtado Avilés**  
**¿Qué es un Pull Request (PR)?** Solicitud para integrar cambios de una rama a otra en el repositorio 

**Definición** 

Un Pull Request permite revisar y discutir un cambio  antes de fusionarlo con la rama destino, por ejemplo  main o development. 

**La idea** 

«Ya hice mi trabajo, ¿lo revisan antes de unirlo al  proyecto?» 

**Plataformas** 

GitHub y Bitbucket: Pull Request. GitLab: Merge  Request.

DAMN · Unidad I · Semestre 2027-1 **02**   
**¿Por qué usar PRs?** 

Beneficios indispensables para el trabajo en equipo 

**01** 

**Coordinar cambios** 

Aísla una tarea y permite  discutirla antes de integrar. Los  PR no eliminan por sí solos los  conflictos.   
**02** 

**Detectar errores** 

La revisión humana y las  pruebas encuentran defectos  antes de integrar el cambio.   
**03** 

**Mantener orden** 

Conecta la tarea, las  

decisiones, las pruebas y la  revisión con un cambio  identificable.

DAMN · Unidad I · Semestre 2027-1 **03**   
**Flujo general de un PR** 

El ciclo de vida del código, desde la creación hasta la integración 

**1\. Crear rama** 

Partir de la base  actualizada. 

**1** 

**2** 

**2\. Trabajar** 

Cambios pequeños y  commits claros.   
**3\. Push** 

Subir la rama al  repositorio remoto. 

**3** 

**4** 

**4\. PR y revisión** 

Describir, probar y  atender observaciones.   
**5\. Merge** 

Integrar con aprobación  y checks requeridos. 

**5** 

**Repetir el ciclo cuando la revisión pide cambios.**

DAMN · Unidad I · Semestre 2027-1 **04**   
**Paso 1: ramas y commits** El trabajo local antes de solicitar la revisión 

**BASH** 

01 git switch development 

02 git pull \--ff-only 

03 git switch \-c feature/salones\-empty-state 04 git add \<archivos\-de-la-tarea\> 

05 git commit \-m "feat: add empty state" 06 git push \-u origin feature/salones\-empty-state 

Sustituir el marcador de archivos por rutas reales. 

**Base común** 

Ejemplo con development: confirmar cuál  es la rama base acordada por el equipo. 

**Buenas prácticas** 

Una rama por tarea; mensajes claros;  cambios pequeños y revisables. 

**Antes de subir** 

Revisar git diff y git status. Añadir sólo los  archivos de la tarea.

DAMN · Unidad I · Semestre 2027-1 **05**   
**Paso 2: PR y code review** La revisión colaborativa del trabajo 

**Creación en la plataforma** 

Comprobar origen y destino. Explicar qué cambió, por  qué y cómo probarlo. 

**Qué revisa otra persona** 

Cumplimiento de la tarea, claridad del código y  posibles errores lógicos. 

**Resultado de la revisión** 

Aprobar, solicitar cambios o comentar. Corregir y  volver a probar antes de integrar.

DAMN · Unidad I · Semestre 2027-1 **06**   
**Conflictos de código** 

Cuando dos cambios compiten por el mismo contenido 

**Qué sucede** 

Git no puede integrar automáticamente dos cambios  incompatibles, por ejemplo sobre las mismas líneas. 

**DIFF** 

01 \<\<\<\<\<\<\< HEAD 

02 versión de la rama actual 

03 \======= 

04 versión que se está integrando 

05 \>\>\>\>\>\>\> development 

Ejemplo de marcadores; no es código ejecutable. 

**Rama actual Otra rama** 

**Archivo en conflicto** 

**Revisar → decidir → probar** 

Quitar los marcadores no demuestra que el  resultado sea correcto.

DAMN · Unidad I · Semestre 2027-1 **07**   
**Resolver conflictos** 

Decidir qué contenido queda con apoyo de VS Code 

**1 Accept Current Change** Conserva el lado actual del conflicto. Verificar el contexto y la etiqueta del  editor. 

**2 Accept Incoming Change** Conserva el cambio que se está integrando; no equivale siempre al  trabajo de otra persona. 

**3 Accept Both Changes** Incluye ambos fragmentos. Revisar y editar el resultado: puede duplicar  lógica o no compilar. 

**4 Compare Changes** Comparar ambas versiones antes de decidir. 

**5 Finalizar** Guardar, revisar y probar. En merge: añadir y confirmar; en rebase: añadir  y continuar con git rebase \--continue.

DAMN · Unidad I · Semestre 2027-1 **08**   
**Estrategias: merge vs rebase** 

Diferentes formas de integrar historias 

| Estrategia  | Qué hace  | Ventaja  | Precaución |
| :---- | :---- | :---- | :---- |
| **git merge**  | Integra historias; puede crear un  commit de fusión. | Conserva commits   existentes. | Resolver conflictos y probar el  resultado. |
| **git rebase**  | Reaplica commits sobre otra base;  crea nuevos IDs. | Historial lineal de la rama.  | No reescribir ramas   compartidas sin coordinación. |

**Acordar la estrategia antes de integrar; ambas pueden producir conflictos.**

DAMN · Unidad I · Semestre 2027-1 **09**   
**Errores comunes y seguridad** Prácticas que debes evitar en el flujo de trabajo 

**01** 

**Malas prácticas** 

Cambios directos a main, PR  demasiado grandes, conflictos  ignorados o integración sin  revisión.   
**02** 

**Secretos** 

No subir contraseñas, tokens ni  claves privadas. Un .env puede  contener secretos; el nombre  del archivo no determina por sí  solo su sensibilidad.   
**03** 

**Respuesta** 

Usar .gitignore y ejemplos sin  secretos. Si una credencial se  publicó, revocarla o rotarla;  borrarla en otro commit no  elimina el historial.

DAMN · Unidad I · Semestre 2027-1 **10**   
**¿Qué es un pipeline?** El filtro automático de calidad 

**Automatización** 

Un workflow ejecuta tareas definidas cuando ocurre un  evento configurado, por ejemplo push o pull\_request. 

**Qué comprueba** 

Puede ejecutar análisis, pruebas y compilación. Sólo  demuestra lo que sus tareas realmente verifican. 

**Herramientas** 

GitHub Actions: .github/workflows/. GitLab CI/CD: .gitlab ci.yml.

DAMN · Unidad I · Semestre 2027-1 **11**   
**El flujo completo: PR \+ pipeline** Integración continua en acción 

**01** 

**1\. Push y PR** 

Se publica un commit  identificable y se abre o  actualiza el PR; el evento  configurado inicia las tareas.   
**02** 

**2\. Ejecución** 

Las tareas comprueban  análisis, pruebas o compilación  según el workflow. Revisar el  log si algo falla.   
**03** 

**3\. Decisión** 

Integrar cuando se cumplan  revisión y reglas del repositorio.  Un check rojo bloquea sólo si  es requerido por la protección o  ruleset aplicable.

DAMN · Unidad I · Semestre 2027-1 **12**   
**QA del PR en KMP y Flutter** 

La evidencia se organiza por ruta y por destino realmente probado 

**KMP** 

Indicar módulo, tarea de prueba y destino.  Probar lógica común no acredita por sí sola  cada integración de plataforma.   
**Flutter** 

Combinar pruebas unitarias, de widgets e  integración según el cambio. Registrar  dispositivo o emulador de la prueba. 

**Evidencia común** Guardar pasos, datos, resultado esperado y observado, commit y captura.  Marcar explícitamente los destinos pendientes.

DAMN · Unidad I · Semestre 2027-1 **13**   
**Salones y POW: una contribución revisable** Todos participan en ambos proyectos durante el semestre 2027-1 

**Salones** 

Historia: filtrar aulas por edificio. Probar  resultado encontrado, filtro sin coincidencias y  regreso conservando el filtro. 

**Evidencia de cada contribución**   
**POW** 

Historia: ajustar un estado o interacción del  juego. Describir entrada, cambio observado y  prueba de regresión de la escena afectada. 

Enlazar issue e historia con el PR, añadir pasos y captura real, atender revisión y registrar la integración. Los 3 PR  y 3 revisiones por alumno son acumulados del curso.

DAMN · Unidad I · Semestre 2027-1 **14**   
**La revisión asegura calidad en equipo** Un Pull Request reúne cambio, discusión y evidencia 

**“Un Pull Request no es sólo subir código: es  un proceso de revisión y colaboración para  asegurar calidad en equipo.**

DAMN · Unidad I · Semestre 2027-1 **15** 

[image1]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABkAAAAZCAYAAADE6YVjAAAD6klEQVR4Xr3VbUxbVRgH8G1CAbGsbBQyJ5khDGM0McToh22abZpsviSby5KpWaZTIMEwtwTceHEUpWauGcyN0ZFKgoExBrEwCjjXF1uLgKItCGOCZUwEIzWD0WYUKrR/73l6W9vL5Js9yS+97T33+fece+65q1at0LxeTyKnhGPmOTge36fXzCvmSIXXrti4AjGcCz7eeY/Hg5npGdLfP4CLFz+HprUNkxN/kMXFRXB9XZwKXoyw5rL2v4fwAXoOuxAulwvqpma8sGMXWRe/AVHRayEWJyA5eTMpkcnhdrupP0973yC+eCBgYWGBnDlzDknSZCrMrHkgGhGRsYgUiemYEcdJKch/TXBQSBg3LWxqGOqk1xlI3NokrlDUv9aIsJpZHRHAfhNFiVFYICNBI6LpC1+I17dM53nUITMjm0RGROPxlFQ89VgaeSJ1M3Y8+wxyDuxFVXEuObDrRSStT4REIiVOp9MfwhYDx5vAQmRB6WTbtp1kY9JGWFu+wKRZQ6Z6dXDe7IFjwIzZfiO5rbsCeU4GRKKHyMDPgyG12HPEpoo9UOxL4MSWLdvJOkkiDNVlmO69Tly//oR5mwWu4R8wY9GTcUMTF/JuYCG0tLQKQjymcIXQVhFy4sTxIiKJi0etPB+VHxWSr2qUmOhsR19rHSpkJ4giLwenj7yD2Nh4YrPdCvnDnFkWwvaikJCirEyyNT0dPzZWcceHSf5bb8JyuRJ1Hx7FoT17yCfZb0NZdAyPJqeQBdeccCSe+47Eoq4jpe9lwDHYianvr5Hb+ib82dWGoZZq3Gj2GdbU4KpSgaxXXyZLvm1m2UjY7hpy4u5vI6RDeRrTViPuDXWRGYsOd/uMGL1WD3t3O5kwfomvVWXouqQiwvvr5e9JWEJkwpClpUVy5/cxjBpbMaZrJKPaJli5e6SvlOMXbpqYwWYVRjq1uDf9FxEEMCdZiNQbeDqXh9m+bUd37Wfk+tmPcbX0OC4VHkV9SS75rqYcjjt2YWFmjpfg31r490doR49nCSOmNvTWV5D+hko05mVDXfQ+TKpPibFe5X+nCJ1ngjbI8IT43yc6X3Efg8GIQa0aDfIPiLq8BN9UnYKmXAbFsSzSpjqHW6NjwgD2PolmAiH+xhWOsdvtOrlcAWb7zlcwddMKyxUlOXvkMAoO7kfe669BmZtJzOrL2P3SPvT09BJuVBQgrB3SUtPSYx4UP1zBbH1ut8vldGC4o45YGy6gs6oUtQXZ6FDkk3GbDZtSnpyTrN90ntm7742VA1gLS0hwS3/6ean7b3fxeF+3ibmhVs32VJ/yaMsKZof0GhMzPj55csMjab5l+h/tH1tVbq54emRnAAAAAElFTkSuQmCC>