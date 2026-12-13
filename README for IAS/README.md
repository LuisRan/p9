# Arquitectura y contrato

## Componentes

| Componente | Responsabilidad |
| --- | --- |
| `shared/commonMain` | Modelos y JSON versionado, deduplicación, antigüedad y transición de pendiente a enviado. Pruebas en JVM. |
| `mobile` | App Android con el módulo KMP. Conserva la vista local, la hora de sincronización y las solicitudes enviadas. La sesión de P7 se mantiene en memoria. |
| `wear` | App Wear OS en Kotlin con interfaz nativa para reloj redondo, desplazamiento por corona o pantalla y cola persistente. |
| `relay` | API HTTP/HTTPS con Node.js y SQLite. Almacena solicitudes y confirmaciones. |
| Práctica 7 | API de Aviso Campus, sesión y restricción por destinatario. El modo autohospedado muestra la confirmación en el detalle. |

La ruta comprobable es Android con Wear OS. El módulo KMP tiene destinos Android y JVM. Se usa una API accesible a ambos dispositivos en la red de la demo, con `10.0.2.2` como alias al host de los emuladores Android. No requiere emparejar por Bluetooth. En un reloj físico, usa una URL HTTPS accesible desde ambos equipos. Los APKs de depuración aceptan HTTP en el alias de emulador y loopback, y la app exige HTTPS para otras direcciones. El relé escucha por defecto en loopback. Para publicar el relé en una red privada, se necesita un proxy HTTPS.

## Intercambio

El relé requiere `Authorization: Bearer <clave>`, con una clave aleatoria y una base por par de dispositivos de prueba. El teléfono y el reloj consultan `GET /v1/state` cada cuatro segundos mientras están abiertos. El servidor entrega la última solicitud y las últimas 200 confirmaciones. La app móvil fusiona por UUID y conserva el timestamp del reloj. Una fecha con 24 horas o más se marca como antigua.

- `PUT /v1/requests/:uuid`: solicitud del teléfono con `id`, `version: 1`, `title` y `createdAt`. Para P7 el teléfono conserva por separado la relación del UUID con servidor, cuenta e ID del aviso. El relé recibe el título por acción explícita de la cuenta. No recibe credenciales de P7 ni el cuerpo del aviso.
- `PUT /v1/events/:uuid`: acción del reloj con `id`, `version: 1`, `source: "wear-os"`, `occurredAt` y `requestId` (`null` en la demo). Las fechas del protocolo son epoch en milisegundos. La app guarda el evento antes de intentar el envío. El UUID se conserva al reintentar y el relé conserva la primera confirmación por solicitud. Se rechazan payloads o versiones inválidas, así como el uso del mismo UUID con otros datos.
- `PUT /v1/inbox/:id/wear-ack`: el teléfono reenvía el UUID como `eventId` y la versión en una solicitud autenticada a P7. Práctica 7 verifica la sesión y la fila de entrega del aviso para ese UID. El servidor guarda la fecha de recepción y conserva la primera respuesta. La hora del reloj describe la acción. La hora de P7 describe el registro en el historial.

## Sin conexión y limitaciones

La demo del reloj funciona sin teléfono o sin relé. Una confirmación de P7 necesita que el reloj haya recibido antes el título. El reloj conserva la cola al cerrar o reiniciar la app. El móvil muestra su copia con la última sincronización y puede retomar la entrega a P7 después de iniciar sesión con la misma cuenta. Con la app cerrada se conserva el estado y la sincronización se reanuda al abrirla. La confirmación de P7 depende de que el móvil y el backend vuelvan a estar disponibles.

La corona genera entrada de desplazamiento y no solicita permisos de sensores. Si el reloj carece de corona, se usa el desplazamiento táctil. Los avisos de esta integración aparecen en el historial de P7 y se consultan por API. No se implementa push al reloj. Se usan datos de demo y entrada de corona simulada en el emulador. La prueba no acredita iOS, un reloj físico ni funcionamiento en segundo plano.

## Versiones y asistencia

Java 21, Gradle 8.14, Android Gradle Plugin 8.11.1, Kotlin 2.2.20, SDK de compilación 36 y Node.js 22 o superior. Codex asistió en implementación, pruebas, documentación y PRs. La verificación y los errores encontrados se registran en la [matriz](../evidence/README.md).
