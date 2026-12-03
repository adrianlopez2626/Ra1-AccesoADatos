# RA1 — Acceso a Datos: Taller Mecánico (`Reparacion`)

Proyecto de Acceso a Datos (2º DAM) aplicado a la gestión de reparaciones en un taller mecánico utilizando Java 21 y Maven.

## Estructura del proyecto

* `datos/`: ficheros de entrada (`reparaciones.csv`, `Reparaciones.xml`) y ficheros de prueba de error (`taller-malformado.xml`, `taller-peligroso.xml`, `taller-coste-erroneo.xml`).
* `salida/`: ficheros generados en ejecución (binarios, XML modificados, HTML, CSV y JSON).
* `xslt/`: hojas de transformación XSLT (`taller-html.xsl`, `taller-csv.xsl`).
* `src/main/java/ad/ra1/`:
    * `modelo/`: entidad `Reparacion`.
    * `ficheros/`: gestión de rutas/directorios (`GestorFicheros`), CSV y acceso binario secuencial/aleatorio (`AccesoFicheros`), además de pruebas de lectura (`BenchmarkLectura`).
    * `xml/`: parseo seguro anti-XXE (`XmlSeguro`), lectura con DOM, StAX y XPath (`LectorXml`), escritura/modificación con guardado seguro (`EscritorXml`) y transformación a HTML, CSV y JSON (`ConversorXml`).
    * `servicio/`: excepción propia (`ReparacionException`) y validaciones/operaciones de negocio (`ServicioTaller`).
    * `app/`: demostración principal (`Main`).
* `src/test/java/ad/ra1/`: pruebas automáticas con JUnit 5 (`TallerFicherosXmlTest`, `ServicioTallerTest`).

## Compilación, ejecución y pruebas

* **Ejecutar pruebas automáticas:**
  ```bash
  mvn test