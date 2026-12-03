# RA1 — Acceso a Datos: Taller Mecánico (`Reparacion`)

Proyecto del RA1 de Acceso a Datos centrado en la gestión de órdenes de reparación de un taller mecánico (`Reparacion`), implementado en Java 21 con Maven.

## Ejecución rápida y pruebas

* Recargar el proyecto en el IDE o ejecutar directamente desde la terminal en la raíz del repositorio:
  * **Pruebas automáticas (JUnit 5):** `mvn test`
  * **Generar documentación Javadoc:** `mvn javadoc:javadoc`
  * **Ejecución principal:** clase `ad.ra1.app.Main`

## Criterios del proyecto (a–g)

### a) Ficheros y directorios
Implementado en `GestorFicheros` usando `Path` y `Files` (nunca `File` ni separadores escritos a mano). Permite crear directorios, copiar, mover, listar, buscar de forma recursiva con patrones glob, consultar atributos básicos de ficheros, eliminar de forma recursiva y bloquear rutas que intenten escapar del directorio base (`resolverSeguro`).

### b) Formas de acceso
Implementado en `AccesoFicheros` y `BenchmarkLectura`. Se lee el CSV de reparaciones, se escribe un fichero binario con registros de tamaño fijo y se realizan lecturas y actualizaciones directas por posición (`RandomAccessFile`), comparando tiempos y criterios de uso según el tamaño o el tipo de consulta.

### c) Leer XML
Implementado en `LectorXml` con `XmlSeguro`. Se leen los datos de reparaciones tanto con DOM como con StAX comprobando que ambos devuelven el mismo resultado, y se realizan consultas con XPath (búsqueda por `id` y filtrado por coste mínimo). Además, se comprueba el comportamiento ante XML malformado y se bloquea `DOCTYPE` para evitar ataques XXE.

### d) Escribir XML
Implementado en `EscritorXml` (con DOM y StAX). Permite generar XML desde el modelo, añadir nuevas reparaciones evitando duplicados de `id`, modificar el coste y eliminar registros, escapando caracteres especiales (`&`, `<`, `>`, comillas) y escribiendo de forma segura mediante fichero temporal y reemplazo.

### e) Convertir XML
Implementado en `ConversorXml` junto con las hojas `xslt/taller-html.xsl` y `xslt/taller-csv.xsl`. Transforma el XML a HTML (con tabla, ordenación y formato visual) y a CSV mediante XSLT, y genera también una salida JSON escapando caracteres especiales.

### f) Excepciones y validación
Implementado con `ReparacionException` y `ServicioTaller`, junto con validaciones en `Reparacion`. Se controlan errores de validación, ficheros inexistentes, XML roto o bloqueado por seguridad, conflictos de `id` y costes inválidos, encadenando causas y mostrando mensajes claros sin exponer rutas internas del sistema.

### g) Pruebas y documentación
Pruebas automáticas con JUnit 5 en `TallerFicherosXmlTest` y `ServicioTallerTest` cubriendo casos normales y de error (14 pruebas en total), documentación Javadoc configurada y generada en `docs/javadoc`, evidencias en `evidencias/` y este `README.md`.