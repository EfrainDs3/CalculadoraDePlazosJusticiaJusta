# Calculadora de plazos procesales · Justicia Justa

Aplicación Android gratuita en español basada en TKWeek. El lanzador abre la calculadora penal del Perú. No requiere registro, servidor, base de datos ni acceso a contactos, llamadas o calendario. El cálculo funciona sin conexión; los enlaces se abren en el navegador.

Elige la etapa, el supuesto y la fecha en el formulario. **Calcular vencimiento** abre el cuadro de plazos, donde aparece primero la fecha calculada. **Editar cálculo** y el botón Atrás recuperan los datos del formulario. El icono de libro abre las fuentes y el alcance.

## Compilar y probar

Requisitos: Android SDK 37 y JDK 21. El plugin de Android resuelve las herramientas de compilación (la comprobación local utilizó Build Tools 36.0.0). Se conserva el aprovisionamiento de toolchains de TKWeek. `local.properties`, ignorado por Git, permite indicar `sdk.dir`.

Desde la raíz, en PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain
```

El APK de prueba se genera con firma debug en `app/build/outputs/apk/debug/Calculadora de Plazos Jus-Jus.apk`.

Para compartir una prueba más ligera, ejecuta `.\gradlew.bat :app:assembleCompact`. El archivo `app/build/outputs/apk/compact/Calculadora de Plazos Jus-Jus.apk` usa la optimización de código y recursos de release. Conserva el identificador de la app de prueba y, al compilar con la misma clave debug, se instala sobre la versión de prueba anterior.

Pruebas de interfaz con un emulador o teléfono conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.thomaskuenneth.tkweek.ProcesalCalculatorTest" --console=plain
```

Código nuevo: `app/src/main/java/com/thomaskuenneth/tkweek/procesal/`. Reutiliza la clonación y normalización de `DateUtilities` y `Calendar.add` del calculador de TKWeek. Usa `America/Lima` y no cuenta días sumando milisegundos.

## Criterio y alcance

La calculadora incorpora diez opciones del cuadro de investigación, control y decisión fiscal. Las reglas se contrastaron con el [CPP oficial actualizado al 08/11/2026](https://diariooficial.elperuano.pe/Normas/obtenerDocumento?idNorma=70003), arts. 143, 334.2, 342, 343.3 y 344.1. Para el cómputo mensual se conserva el [Código Civil oficial](https://diariooficial.elperuano.pe/Normas/obtenerDocumento?idNorma=60), arts. 183.2 y 184. El cómputo natural de las diligencias preliminares se apoya también en el [fundamento 5.11 de la resolución judicial 244-2017-2](https://scc.pj.gob.pe/wps/wcm/connect/00b71d00436e62e69537df41c29755ea/Control%2Bde%2BPlazo%2BDiligencias%2BPreliminares%2B244-2017-2.pdf?CACHEID=00b71d00436e62e69537df41c29755ea&MOD=AJPERES), que cita la Casación 66-2010, Puno.

| Opción | Plazo y condición | Base legal |
| --- | --- | --- |
| Preparatoria ordinaria | 120 días naturales | Art. 342.1 |
| Prórroga ordinaria | Una prórroga fiscal concedida, de 1 a 60 días naturales, sobre el vencimiento original | Art. 342.1 |
| Preparatoria compleja | 8 meses calendario | Art. 342.2 |
| Prórroga compleja | Prórroga judicial concedida, de 1 a 8 meses, sobre el vencimiento original | Art. 342.2 |
| Preliminares simples | 60 días naturales por defecto; permite un plazo fiscal total distinto en días o meses | Art. 334.2 |
| Preliminares complejas | Exige ingresar el plazo fiscal total fijado, en días o meses; no asigna un plazo predeterminado | Art. 334.2 |
| Control de preliminares | 5 días hábiles para acudir al juez tras el rechazo de la solicitud de término o el plazo fiscal cuestionado | Art. 334.2 |
| Pronunciamiento tras orden judicial de conclusión | 10 días hábiles | Art. 343.3 |
| Decisión fiscal tras conclusión ordinaria | 15 días hábiles | Art. 344.1 |
| Decisión fiscal tras conclusión compleja | 30 días hábiles | Art. 344.1 |

El usuario elige la referencia que corresponda al expediente. Para preliminares debe identificar la fecha de conocimiento fiscal pertinente; para los plazos de control y decisión debe identificar el acto y la fecha jurídicamente eficaz que los inicia. La app no determina cuándo surte efecto una notificación, incluidas las electrónicas. Los plazos de 10, 15 y 30 días no se activan automáticamente al vencer la investigación: requieren la orden judicial o la conclusión fiscal correspondiente. El control de cinco días del art. 334.2 requiere una solicitud previa al fiscal; es distinto del cuestionamiento del archivo del art. 334.5.

Los días naturales excluyen la referencia y comienzan el día calendario siguiente. Los meses se cuentan de fecha a fecha y se usa el último día del mes cuando falta el equivalente. Cada prórroga se suma al vencimiento original y ambos vencimientos permanecen visibles. Los máximos de 180 días o de 16 meses dependen de que se haya concedido íntegramente la prórroga; no son automáticos. Marcar que fue concedida es una declaración del usuario, y la app no concede ni verifica prórrogas.

En preliminares, un plazo fiscal distinto significa el **plazo total desde la referencia**: no se añade automáticamente a los 60 días. La duración ingresada debe provenir de la disposición fiscal; la aplicación no decide si es razonable.

### Días hábiles, feriados y suspensiones

Los plazos hábiles comienzan el siguiente día hábil. Se excluyen sábados, domingos y las fechas adicionales indicadas por el usuario. Para ello se ingresan los feriados y días de suspensión aplicables en formato `dd/mm/aaaa`, separados por comas o saltos de línea; una suspensión de varios días requiere indicar cada fecha.

No se incorpora automáticamente un calendario judicial ni resoluciones de una sede. El resultado hábil se presenta como provisional mientras el usuario no confirme que revisó el calendario del período. Esa confirmación expresa la revisión del usuario; no constituye una validación oficial. La lista de inhábiles se aplica a los plazos hábiles, sin modificar automáticamente los vencimientos naturales o mensuales por caer en domingo u otro día inhábil. Cualquier ajuste procesal de estos últimos debe contrastarse con el expediente.

El alcance excluye diligencias preliminares con detención, crimen organizado y prisión preventiva.

## Un solo archivo de marca y enlaces

Editar **`config/brand.json`**:

```json
{
  "brandName": "Nombre del cliente",
  "appName": "Calculadora de Plazos Jus-Jus",
  "publicPageUrl": "https://dominio-del-cliente.pe/descargar/",
  "apkUrl": "https://dominio-del-cliente.pe/archivos/calculadora.apk"
}
```

Las URL del ejemplo son ilustrativas. En la configuración entregada están vacías porque el dominio está pendiente. Así no se ofrece un enlace ni un QR falsos.

`brandName` identifica al estudio en la pantalla y en la página. `appName` da nombre al icono de Android y al archivo APK. `publicPageUrl` alimenta el enlace de difusión de la app y el QR. `apkUrl` alimenta el botón web. Tras cambiar el archivo hay que recompilar la app y regenerar la página; no se consulta configuración remota. No editar el `config.js` generado.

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

El APK incluye la licencia MIT y los avisos de autoría de TKWeek en `assets/licenses/TKWeek.txt`. Se conservan `LICENSE` y las atribuciones de dependencias. El código histórico permanece para reutilización, pero el lanzador abre la calculadora y ya no programa las alarmas del calendario anterior.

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

### Ampliación del cuadro del cliente (08/12/2026)

Las diez reglas del cuadro están implementadas en `ProcessRules.kt`, con formularios por etapa en `ProcessCalculatorScreen.kt`. La declaración de complejidad corresponde al fiscal; la pantalla muestra los criterios del cuadro como información y no clasifica automáticamente un expediente.

Comprobación de esta ampliación: **144 pruebas unitarias aprobadas**, incluidas 34 del nuevo motor y cuatro basadas en el documento del cliente; **9 pruebas de interfaz aprobadas en Android 16 / API 36**. Cubren prórroga compleja, plazo fiscal variable, calendario provisional/confirmado, inhábiles declarados, cambio de etapa tras un error y recreación de pantalla. La automatización espera el cierre del teclado antes de pulsar controles que cambian de posición.

La página actualizada pasó revisión en Edge a 390, 768 y 1440 píxeles con las diez opciones, logo cargado y sin desbordes ni errores JavaScript. El APK de `delivery/` incorpora la ampliación y conserva la firma debug.
