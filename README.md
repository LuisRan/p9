# Confirmación Campus · Práctica 9

App de Wear OS para confirmar una actividad sin el teléfono y app Android para consultar la fecha y el estado del registro. La integración con Aviso Campus permite enviar un aviso de Práctica 7 al reloj y guardar su confirmación en el historial de la cuenta.

[English](README.en.md) · [Enunciado](<Práctica 09 - Aplicación para un vestible - 2027-1.md>) · [Arquitectura y contrato](<README for IAS/README.md>) · [Matriz de pruebas](evidence/README.md) · [Sprint y autoría](<README for IAS/sprint.md>) · [Tablero del sprint](https://github.com/users/LuisRan/projects/1)

## Ejecutar la app individual

Requisitos: JDK 21, SDK Android 36, herramientas de plataforma y Node.js 22 o posterior. Usa un AVD Android y un AVD Wear OS 4 o posterior. Puedes descargar los APKs de depuración del artefacto `confirmacion-campus-debug` de un [CI exitoso](https://github.com/LuisRan/p9/actions/workflows/ci.yml). También puedes compilarlos desde la raíz:

```sh
./gradlew :shared:jvmTest :mobile:assembleDebug :wear:assembleDebug
node --test relay/server.test.mjs
adb devices
adb -s <telefono> install -r mobile/build/outputs/apk/debug/mobile-debug.apk
adb -s <reloj> install -r wear/build/outputs/apk/debug/wear-debug.apk
```

Arranca el relé en la máquina de desarrollo. Guarda la clave fuera de Git y reutilízala cuando reinicies el relé junto con la misma base SQLite.

```sh
export P9_RELAY_KEY="$(openssl rand -hex 24)"
node relay/server.mjs
```

1. Abre **Confirmación** en el reloj y **Confirmación Campus** en el móvil. En cada app abre **Configurar relé**. Usa `http://10.0.2.2:8790` en los emuladores Android y la misma clave en ambos.
2. En el reloj elige **Confirmar demo**. En el móvil comprueba origen, fecha, estado y última sincronización. Si el registro supera 24 horas, se muestra como antiguo.
3. Detén el relé. Pulsa **Confirmar demo**, cierra y vuelve a abrir la app del reloj. El registro queda en el dispositivo y aparece como pendiente. En el teléfono se conserva la copia local con su fecha original. Vuelve a levantar el relé con la misma clave y base y deja abiertas ambas apps para que reintenten.
4. En Wear OS gira la corona o usa la simulación **Rotary input** del emulador. El gesto desplaza la vista e incrementa el indicador. También puedes desplazarte con el dedo. La corona no requiere un permiso en tiempo de ejecución.
5. En el móvil comprueba los temas guinda y azul y los modos claro y oscuro desde **Apariencia**.

## Integración con Práctica 7

Usa `main` del [repositorio P7](https://github.com/LuisRan/p7), que incluye la [confirmación Wear OS](https://github.com/LuisRan/p7/pull/6). Prepara el modo autohospedado y envía un aviso a una cuenta de prueba mediante Aviso Campus. Para la demo local puedes arrancar la API de P7 con una base independiente:

```sh
# Desde un clon de P7
npm --prefix backend ci
export AVISO_DB="$PWD/demo-wear.sqlite"
node backend/hosted.js
```

1. En Confirmación Campus, entra a P7 con la cuenta destinataria. El emulador usa `http://10.0.2.2:8787`; para otro entorno usa una URL HTTPS.
2. Pulsa **Elegir aviso para el reloj** y selecciona un aviso. Con el relé activo el título aparece en el reloj. Pulsa **Confirmar aviso**.
3. El teléfono guarda la confirmación en P7 usando su sesión. Verifica **Confirmado en P7** y abre el detalle del aviso en la app Aviso Campus.
4. Para comprobar el rechazo de permisos y el reintento de la misma confirmación, ejecuta desde P7 `node --test backend/test/hosted-wear.test.js`. La cuenta que carece de la entrega recibe 404 y una solicitud sin sesión recibe 401.

## Contribución

Abre una rama por tarea desde `main`, vincula el issue y documenta problema, cambio, pruebas y evidencia en inglés en el PR. Pide revisión de otra persona y conserva los checks en verde. GitHub Actions comprueba el diff, compila ambos APKs y ejecuta pruebas de Kotlin y del relé. Consulta la [guía de QA](08_QA%20en%20Pull%20Requests.md).
