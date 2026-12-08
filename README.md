# Calculadora de plazos procesales · Justicia Justa

Aplicación Android gratuita en español basada en TKWeek. El lanzador abre la calculadora penal del Perú. No requiere registro, servidor, base de datos ni acceso a contactos, llamadas o calendario. El cálculo funciona sin conexión; los enlaces se abren en el navegador.

## Compilar y probar

Requisitos: Android SDK 37 y JDK 21. El plugin de Android resuelve las herramientas de compilación (la comprobación local utilizó Build Tools 36.0.0). Se conserva el aprovisionamiento de toolchains de TKWeek. `local.properties`, ignorado por Git, permite indicar `sdk.dir`.

Desde la raíz, en PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain
```

APK: `app/build/outputs/apk/debug/app-debug.apk`. Es una versión de prueba con firma debug.

Pruebas de interfaz con un emulador o teléfono conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.thomaskuenneth.tkweek.ProcesalCalculatorTest" --console=plain
```

Código nuevo: `app/src/main/java/com/thomaskuenneth/tkweek/procesal/`. Reutiliza la clonación y normalización de `DateUtilities` y `Calendar.add` del calculador de TKWeek. Usa `America/Lima` y no cuenta días sumando milisegundos.

## Criterio y alcance

Verificado el 07/12/2026: [CPP oficial actualizado al 08/11/2026](https://diariooficial.elperuano.pe/Normas/obtenerDocumento?idNorma=70003), art. 342 (página 36 del PDF) y art. 143 (página 15). Cómputo mensual: [Código Civil oficial](https://diariooficial.elperuano.pe/Normas/obtenerDocumento?idNorma=60), arts. 183.2 y 184.

Se calculan fechas calendario desde la referencia que elige el usuario. El aplicativo no determina cuándo surte efecto una notificación ni contiene un calendario judicial. El cuadro deja pendientes los ajustes por días inhábiles y suspensiones; deben verificarse con el expediente y las resoluciones correspondientes. No se traslada automáticamente un domingo al lunes.

No incluye diligencias preliminares, crimen organizado, prisión preventiva ni prórroga compleja. Marcar la confirmación de prórroga es una declaración del usuario; la app no concede prórrogas.

## Un solo archivo de marca y enlaces

Editar **`config/brand.json`**:

```json
{
  "brandName": "Nombre del cliente",
  "publicPageUrl": "https://dominio-del-cliente.pe/descargar/",
  "apkUrl": "https://dominio-del-cliente.pe/archivos/calculadora.apk"
}
```

Las URL del ejemplo son ilustrativas. En la configuración entregada están vacías porque el dominio está pendiente. Así no se ofrece un enlace ni un QR falsos.

`brandName` alimenta el nombre del lanzador, la pantalla y la página. `publicPageUrl` alimenta el enlace de difusión de la app y el QR. `apkUrl` alimenta el botón web. Tras cambiar el archivo hay que recompilar la app y regenerar la página; no se consulta configuración remota. No editar el `config.js` generado.

La identidad de Justicia Justa está incorporada: logo completo en la cabecera, símbolo en el icono adaptativo y el arranque, turquesa original `#00B4B1`, botones `#007D80` (contraste 4.95:1 con texto blanco), gris grafito y superficies claras. La página usa la misma identidad. El PNG entregado por el cliente se conserva íntegro en `branding/justicia-justa-logo.png`; Android y CSS omiten su margen transparente al mostrarlo. Los vectores del icono se regeneran con `scripts/prepare_brand_vectors.py` usando las dependencias de QA.

## Generar página y QR

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r scripts/requirements-download.txt
.\.venv\Scripts\python.exe scripts/build_download.py
```

Se genera **`web/download/dist/`** con HTML, CSS, JS, configuración derivada, licencia y, cuando existe `publicPageUrl`, **`qr.png` y `qr.svg`**. El QR apunta a la página, nunca directamente al APK. No depende de un servicio externo de QR. Usa SVG para imprimir afiches y PNG para compartir.

Subir todo el contenido de `dist/` a la ruta configurada en `publicPageUrl`. También se puede insertar mediante iframe en la web del cliente. Conservar las rutas relativas de los archivos. Alojar el APK con HTTPS y acceso público directo, sin inicio de sesión.

Vista previa local:

```powershell
.\.venv\Scripts\python.exe -m http.server 8765 --directory web/download/dist
```

Abrir `http://localhost:8765/`. El generador admite `--config` y `--output` alternativos. `--preview` permite HTTP solo en localhost para QA; un QR local no sirve para un afiche ni para otros teléfonos. El QR definitivo requiere la URL pública real. Si cambia esa URL, regenerarlo antes de imprimir.

Pruebas del generador, incluida decodificación real del QR:

```powershell
.\.venv\Scripts\python.exe -m pip install -r scripts/requirements-qa.txt
.\.venv\Scripts\python.exe scripts/test_download.py
```

Después de compilar el APK, `scripts/test_download_browser.py` usa Edge en modo headless para probar los estados pendiente y configurado a 390, 768 y 1440 píxeles, y verifica la integridad de una descarga real del APK. Las capturas se guardan en `.qa/web/` (ignorado por Git).

El workflow `Prepare Download Page` prepara un artefacto `download-page` para integrar en la web del cliente. Se retiró el despliegue rsync al alojamiento del proyecto anterior; no publica en servidores ajenos.

Compartir `publicPageUrl` desde Instagram, TikTok o mensajes.

## Pendiente para publicar con la marca del cliente

1. Confirmar el nombre de publicación y el dominio. El logo y la identidad visual de Justicia Justa ya están integrados. Completar las URL en `config/brand.json`.
2. Definir `applicationId`, versión y clave de firma de producción. La prueba conserva el identificador de TKWeek con sufijo `.debug`. Mantener la clave privada fuera de Git.
3. Compilar y firmar release, alojar el APK y la página, regenerar el QR y probar la descarga y una impresión desde un teléfono.
4. Revisar el criterio jurídico con el responsable de la publicación y actualizar la verificación cuando cambie la norma.

## Licencia y proyecto activo

Se conserva `LICENSE` (MIT), los avisos de autoría de TKWeek y las atribuciones de dependencias. La pantalla permite consultar las licencias. El código histórico permanece para reutilización, pero el lanzador abre la calculadora y ya no programa las alarmas del calendario anterior.

La copia anidada `CalculadoraPlasosJusticiaJusta/` es una copia local ignorada. El proyecto activo y los cambios están en la raíz.

## Comprobación de esta entrega (07/12/2026)

Compilación debug correcta. Pasaron 106 pruebas unitarias (12 nuevas del motor), 5 pruebas de interfaz en Android 16 / API 36 y 5 pruebas del generador web. La página pasó revisión en Edge a 390, 768 y 1440 px, sin errores JavaScript ni desbordes; se verificó por SHA-256 una descarga real del APK.

| Caso | Resultado comprobado |
| --- | --- |
| 10/03/2026 + 120 días, primer día 11/03 | 08/07/2026 |
| 10/03/2026 + 8 meses | 10/11/2026 |
| Vencimiento ordinario + prórroga concedida de 30 días | 07/08/2026; conserva 08/07/2026 como original |
| Sin prórroga concedida | Solo vencimiento original |
| 30/06/2026 + 8 meses | 28/02/2027, sin traslado automático por domingo |
| 30/06/2027 + 8 meses | 29/02/2028 |
| Prórroga de 61 días | Rechazada sin mostrar un resultado nuevo |

También se comprobó el selector de fecha en español, el rechazo de fechas imposibles, la limpieza de resultados al editar y la conservación del resultado al recrear la actividad.

La carpeta local ignorada `delivery/` contiene una copia del APK de prueba, la página preparada y su ZIP, capturas e informe JSON. El QR público queda pendiente de la URL real; se probó su generación y lectura con direcciones de prueba.
