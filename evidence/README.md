# Matriz de pruebas

**Reloj:** AVD P9_Wear_API34, Wear OS con Android 14 API 34, perfil Large Round, resolución 454 × 454. La corona se simuló con `adb shell input rotaryencoder scroll --axis SCROLL,1.5`. **Teléfono:** AVD Medium Phone API 37, imagen Google Play arm64. Las cuentas y los avisos son datos de prueba.

| Caso | Pasos y datos | Resultado esperado y observado |
| --- | --- | --- |
| Instalación y demo individual | Instalar ambos APKs, configurar el relé y confirmar la demo. | Los APKs arrancaron y el móvil mostró origen Wear OS, fecha, estado y última sincronización. [Captura](phone-synced.png) |
| Entrada propia del reloj | Inyectar un giro de corona en el AVD. | La pantalla se desplazó y mostró «Corona detectada». Los valores de entrada son simulados. [Captura](watch-rotary.png) |
| Sin red y reapertura | Activar modo avión en el reloj, apagar su Wi-Fi, confirmar y relanzar el proceso. | El registro y la hora se conservaron. La interfaz mostró un pendiente y datos locales. [Captura](watch-offline-reopened.png) |
| Reconexión | Desactivar modo avión, recuperar Wi-Fi y volver a la app del reloj. | El pendiente desapareció, SQLite pasó de una a dos confirmaciones y se conservó la hora del evento. [Captura](watch-reconnected.png) |
| Antigüedad | Ejecutar la prueba JVM con una diferencia de 86 399 999 ms y otra de 86 400 000 ms. | La fecha se clasifica como antigua a partir de 24 horas. |
| Duplicados y reinicio del relé | Ejecutar `node --test relay/server.test.mjs`. Enviar UUID repetido, UUID de evento distinto para la misma solicitud y reiniciar SQLite. | Se conservó la primera confirmación. El servidor restauró solicitud y confirmación del almacenamiento. |
| Intercambio con Práctica 7 | Iniciar sesión como Ana, elegir «Horario de biblioteca» en el móvil y abrirlo en el reloj. | Se mostró el título en el reloj. [Aviso](watch-p7-notice.png) · [Confirmación](watch-p7-confirmed.png) |
| Error recuperable en P7 | Detener temporalmente la API autohospedada y confirmar el aviso en el reloj. Volver a habilitarla con la misma base. | El relé recibió la acción mientras P7 estaba detenido. El teléfono mostró «Confirmación pendiente» y después «Confirmado en P7». La consulta autenticada de P7 devolvió `wearAcknowledgedAt`. [Pendiente](phone-p7-pending.png) · [Registrada](phone-p7-confirmed.png) · [Detalle en Aviso Campus](p7-inbox-detail.png) |
| Apariencia | Desde el estado inicial guinda claro, alternar a azul y oscuro. | Se aplicaron los cambios de acento y fondo sin perder la confirmación. [Guinda claro](phone-synced.png) · [Azul oscuro](phone-blue-dark.png) |
| Permisos de Práctica 7 | Ejecutar `node --test backend/test/hosted-wear.test.js` desde P7. | Sin sesión se obtuvo 401, una cuenta ajena recibió 404 y el primer resultado para la cuenta autorizada se conservó en el reintento. |

Pruebas de código: `./gradlew :shared:jvmTest :mobile:assembleDebug :wear:assembleDebug`. Se corrigió una discrepancia entre los destinos JVM de Kotlin y Java y se habilitó el plugin de serialización en el módulo Android. La compilación de ambos APKs y el test de Kotlin finalizaron correctamente con JDK 21.

Código de la prueba en emuladores: [P9 `1aa164a`](https://github.com/LuisRan/p9/commit/1aa164a) y [P7 `41332cd`](https://github.com/LuisRan/p7/pull/6/commits/41332cdde85215a9a8684ea8f7bebbd7445ca3ff). El análisis de Flutter y la compilación del APK de P7 pasaron con Flutter 3.38.9 y JDK 21. En la Mac, Flutter seleccionó inicialmente JDK 25 y Gradle 8.14 falló. Se repitió la compilación con `GRADLE_OPTS="-Dorg.gradle.java.home=$JAVA_HOME"` usando JDK 21.
