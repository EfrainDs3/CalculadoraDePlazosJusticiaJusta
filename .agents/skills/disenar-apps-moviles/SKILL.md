---
name: disenar-apps-moviles
description: Diseñar, rediseñar y revisar pantallas y flujos de apps móviles para Android e iOS. Usar cuando se pida mejorar la interfaz de una app, proponer un diseño a partir de una captura, implementar una pantalla móvil o evaluar su usabilidad. Adaptar las decisiones al proyecto, incluidos React Native y Expo.
---

# Diseño de apps móviles

## Entender la pantalla

- Identificar quién la usa, qué quiere averiguar o hacer y qué resultado le indica que terminó. Usar esa tarea para decidir qué debe ver primero. En una pantalla de consulta, el dato buscado puede ser más importante que un botón.
- Revisar la pantalla actual, una pantalla vecina, la navegación y los componentes disponibles. Si hay captura de referencia, extraer de ella la jerarquía, el espaciado, la tipografía y los patrones de interacción. Para una app nueva, elegir una dirección visual acorde al público y aplicarla de forma consistente.
- Ajustar la entrega al pedido. Para una revisión, señalar los problemas según su impacto y proponer correcciones concretas. Para una propuesta, describir la pantalla de arriba abajo y el recorrido principal. Para una implementación, cambiar la vista real y conectarla a sus acciones y datos existentes.

## Diseñar la jerarquía y el recorrido

- Ordenar la primera vista según la pregunta de la persona. Por ejemplo, para consultar un permiso, agrupar su estado y fecha de vigencia junto al identificador del vehículo. Llevar el historial al segundo nivel si ya existe ese destino.
- Elegir una composición adecuada al contenido. Usar filas alineadas para comparar elementos, secciones con títulos para agrupar información y tarjetas cuando cada elemento sea independiente. Diferenciar título, dato y etiqueta mediante tamaño, peso y espacio. Reservar el color de acento para la interacción o el dato prioritario.
- Escribir las acciones con un verbo y un objeto concretos, como «Ver permiso» o «Guardar cambios». Dar jerarquía a la acción principal cuando haga falta. Respetar el idioma del producto. Asociar cada icono ambiguo con una etiqueta comprensible.
- Elegir navegación según el recorrido. Usar pestañas para destinos principales frecuentes y una vista de detalle para profundizar en un elemento. Al volver, recuperar la selección, los filtros y la posición cuando corresponda.
- Diseñar los estados que realmente admite el flujo. Diferenciar una consulta en curso, un resultado vacío y un fallo. Por ejemplo, mostrar «Aún no tienes una unidad asignada» solo tras una consulta exitosa sin unidad. Si falla la consulta, explicar el problema y ofrecer reintentar cuando el proyecto lo permita. Usar únicamente datos y acciones disponibles.

## Implementar para el teléfono

- Reutilizar el tema, la iconografía, los componentes y el sistema de navegación del proyecto. En React Native con Expo, comprobar en el manifiesto las versiones y librerías instaladas, e inspeccionar cómo resuelve la app las áreas seguras y el teclado. Aplicar los márgenes del sistema una sola vez.
- Hacer que el texto crezca y que los contenidos largos se ajusten. Mantener el último campo y la acción de guardado al alcance con el teclado abierto. Dar espacio a los controles táctiles contiguos. Tomar como objetivo 44 × 44 pt en iOS y 48 × 48 dp en Android para el área interactiva.
- Expresar los estados con palabras además del color. Proporcionar nombres y roles accesibles a los controles, ordenar su lectura y respetar el tamaño de texto del sistema. Mantener una alternativa visible para acciones esenciales activadas mediante gestos.

## Comprobar y entregar

- Recorrer la tarea desde su entrada habitual hasta el resultado y probar el regreso. Si hay vista previa o emulador, revisar una pantalla estrecha, texto ampliado y el estado alternativo de mayor impacto. En un formulario, abrir el teclado y llegar al último campo.
- Si el trabajo parte de una captura, comparar la versión obtenida a una escala similar. Corregir recortes, controles solapados y diferencias de jerarquía. Si solo hay acceso al código, identificar qué se pudo verificar y qué necesita revisión en dispositivo.
- Entregar el resultado solicitado con una explicación breve de la decisión visual principal y su efecto en la tarea. En implementaciones, resumir también las comprobaciones ejecutadas.
