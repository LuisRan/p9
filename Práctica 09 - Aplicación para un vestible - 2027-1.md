**Instituto Politécnico Nacional** 

**Escuela Superior de Cómputo** 

| Programa académico / Plan de estudios |
| :---: |
| Ingeniería en Sistemas Computacionales / 2020 |

| Unidad de aprendizaje |
| :---: |
| Desarrollo de aplicaciones móviles nativas |

**Práctica 9: Aplicación para un vestible** 

Semestre 2027-1 · Grupo 7CV4 · Fecha de entrega: por confirmar en Classroom. 

Desarrollar un caso de uso que pueda ejecutarse en el vestible y consultarse en una app móvil  complementaria. Primero se demuestra el trabajo individual y después una integración con un  proyecto previo. Se evalúan la sincronización y el comportamiento sin conexión. 

**Parte 1\. Aplicación individual** 

• Usa Wear OS como ruta de referencia con un emulador o un reloj compatible. Registra el  dispositivo, la versión y cómo lo probaste. No es necesario comprar un reloj. Si una capacidad no  se puede verificar en el emulador, decláralo. 

• Elige una función acotada, como registrar una tarea, confirmar un recordatorio o consultar  actividad. En el reloj, la persona debe identificar el estado, hacer la acción y comprobar que el  dato se conserva al cerrar y volver a abrir la app. Usa controles legibles para pantalla pequeña. 

• Prueba al menos una capacidad del vestible, como un sensor o una entrada propia del dispositivo.  Explica qué sucede si no está disponible o se deniega el permiso. Distingue los datos simulados  de las mediciones reales y no presentes estas últimas como diagnóstico. 

**KMP, Flutter e integración del vestible** 

• Para la app móvil elige KMP o Flutter. Indica qué destinos móviles probaste. En el reloj usa  herramientas compatibles con su plataforma, como Kotlin y Compose para Wear OS. Explica qué  lógica aprovechas en ambos y qué implementaste de forma específica. 

• También puedes usar watchOS con su interfaz y herramientas nativas, documentando las  pruebas. Si se trata de una pulsera de sistema cerrado, verifica que su SDK o API permita la  integración. No presupongas que admite instalar una app de Wear OS.  
**Aplicación móvil e intercambio de datos** 

• En el teléfono, muestra el caso de uso y una vista del dato del vestible. Indica su origen, fecha,  unidad cuando corresponda, estado y última sincronización. Conserva los temas guinda y azul, y  los modos claro y oscuro de la app móvil. 

• Elige un transporte y justifica por qué funciona con el par de dispositivos. Data Layer se usa entre  un reloj Wear OS y un móvil Android compatible. Para otros destinos, prueba una API remota o la  integración admitida por el fabricante. 

• Define un ID estable, una versión del mensaje y qué harás si llega duplicado. Muestra un dato  pendiente y qué pasa al desconectar, reiniciar y reconectar. Identifica también un dato antiguo.  No muestres un valor de caché como si fuera una lectura nueva. 

• Usa almacenamiento local y explica qué funciona sin el teléfono o sin internet y qué queda  pendiente. Una API de salud, como Health Connect, no sustituye por sí sola el protocolo de  comunicación del dispositivo. 

**Parte 2\. Integración colaborativa** 

• Extiende la Práctica 7 o un proyecto previo con una acción del vestible, por ejemplo consultar una  tarea, reconocer un aviso o enviar un estado. Explica en qué parte se valida el permiso de acceso. 

• Si usas notificaciones, explica si el aviso es local, se refleja desde el teléfono o llega desde un  servicio remoto. Demuestra el origen y el resultado. Puedes usar Firestore, Realtime Database u  otro backend que cumpla el contrato. 

**Pruebas, defensa y evaluación** 

• Evidencia individual. Muestra instalación, navegación, acción principal y recuperación del dato al  volver a abrir. Identifica el reloj o emulador, la capacidad probada, si los datos son reales o  simulados y qué app móvil verificaste. 

• Evidencia del equipo. Muestra una acción completa y un error recuperable, en video o en vivo.  Documenta la desconexión, reconexión, duplicados y permisos rechazados. Prueba el  intercambio en ambos sentidos si el caso lo requiere. 

Rúbrica: funcionalidad 25 %, diseño y experiencia de usuario 25 %, documentación 25 % y  presentación 25 %. Funcionalidad incluye las pruebas y la integración. Documentación incluye  arquitectura, versiones, contratos, limitaciones e instrucciones reproducibles. Identifica las  aportaciones individuales al trabajo del equipo.  
**Entrega y proceso del semestre** 

• En Classroom, entrega la liga al repositorio público de GitHub. En el README.md y la  documentación Markdown, separa la app individual de la integración en equipo. Incluye  instrucciones, evidencias completas y legibles, y las limitaciones de las pruebas. No se pide un  informe adicional en Word o PDF. 

• Trabajar en ramas por propósito. Cada entrega entra por un PR con título y descripción en inglés:  problema, cambio, forma de prueba y evidencia visual. Vincular el issue, atender la revisión de  otra persona y conservar los checks de CI en verde antes de integrar. El autor no aprueba su  propio PR. 

• Usar GitHub Projects para el backlog: historias, criterios de aceptación, prioridad, estimación  relativa, estado e iteración. Registrar Objetivo del Sprint, trabajo seleccionado, revisión del  incremento y una mejora de retrospectiva. Los puntos no son horas ni calificación individual. 

• Mantener README en español e inglés, instrucciones reproducibles, matriz de pruebas y carpeta  README for IAS con arquitectura, decisiones, estado y limitaciones. Actualizar la documentación  junto con el cambio que la afecta. Declarar herramientas de IA, tareas asistidas y cómo se verificó  el resultado, incluidos errores detectados. 

• Todos deben ayudar en los proyectos Salones y POW. El docente coordina issues y alcances;  cada estudiante identifica sus contribuciones y revisiones en ambos repositorios. Se respeta la  tecnología existente y no se convierte un proyecto completo a otro framework. Estos aportes  forman parte del proyecto del semestre y se distinguen de las funciones de esta práctica. 

• La autoría y la defensa son individuales, incluso si se usa un repositorio del equipo o se comparte  hardware. Identificar commits, PR, revisiones y resultados propios. El mínimo de tres PR y tres  revisiones por estudiante del curso se acumula durante el semestre; no se exige repetirlo por cada  práctica. 

• La evaluación comprueba funcionalidad, explicación del código, pruebas y proceso verificable. Un  PR ausente o CI fallida no constituye entrega completa conforme al anexo vigente. Los plazos,  incidencias y penalizaciones se rigen por las instrucciones vigentes del docente. 

Fecha de entrega: por confirmar en Classroom. 

**Referencias de apoyo** 

Wear OS: https\://developer.android.com/training/wearables/get-started/creating 

Data Layer: https\://developer.android.com/training/wearables/data/overview 

Destinos Flutter: https\://docs.flutter.dev/reference/supported-platforms