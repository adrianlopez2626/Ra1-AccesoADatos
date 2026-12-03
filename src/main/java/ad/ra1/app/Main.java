package ad.ra1.app;

import ad.ra1.ficheros.AccesoFicheros;
import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Reparacion;
import ad.ra1.servicio.ReparacionException;
import ad.ra1.servicio.ServicioTaller;
import ad.ra1.xml.ConversorXml;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Demostración completa del taller mecánico (Apartados 1 a 6). */
public class Main {

    public static void main(String[] args) throws Exception {
        GestorFicheros gestor = new GestorFicheros();
        AccesoFicheros acceso = new AccesoFicheros();
        LectorXml lectorXml = new LectorXml();
        EscritorXml escritorXml = new EscritorXml();
        ConversorXml conversorXml = new ConversorXml();
        ServicioTaller servicioTaller = new ServicioTaller();

        Path origenCsv = Path.of("datos", "reparaciones.csv");
        Path origenXml = Path.of("datos", "Reparaciones.xml");

        // Apartado 1: directorios, copia, listado, búsqueda, seguridad y borrado
        Path carpeta = Path.of("salida", "informes", "2026");
        gestor.crearDirectorio(carpeta);
        Path copiaCsv = carpeta.resolve("reparaciones_copia.csv");
        gestor.copiar(origenCsv, copiaCsv, true);

        System.out.println(gestor.describir(copiaCsv));
        System.out.println("Listar carpeta: " + gestor.listar(carpeta));
        System.out.println("Buscar *.csv: " + gestor.buscarRecursivo(Path.of("salida"), "*.csv"));

        try {
            gestor.resolverSeguro(carpeta, "../../secreto.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("Ruta bloqueada: " + e.getMessage());
        }
        gestor.eliminarRecursivo(Path.of("salida", "informes"));

        // Apartado 2: lectura CSV, binario secuencial y acceso aleatorio
        List<Reparacion> reparacionesCsv = acceso.leerCsv(origenCsv);
        Path binario = Path.of("salida", "reparaciones.dat");
        acceso.escribirBinario(binario, reparacionesCsv);

        System.out.println("Binario posición 1 antes: " + acceso.leerRegistro(binario, 1));
        acceso.actualizarHoras(binario, 1, 5);
        System.out.println("Binario posición 1 después: " + acceso.leerRegistro(binario, 1));

        // Apartado 3: lectura XML con DOM y StAX + consultas XPath
        List<Reparacion> porDom = lectorXml.leerConDom(origenXml);
        List<Reparacion> porStax = lectorXml.leerConStax(origenXml);
        System.out.println("DOM: " + porDom.size() + " | StAX: " + porStax.size()
                + " | Mismo resultado: " + porDom.equals(porStax));
        System.out.println("XPath id=3: " + lectorXml.buscarPorId(origenXml, 3));
        System.out.println("XPath coste > 200: "
                + lectorXml.filtrarPorCosteMinimo(origenXml, new BigDecimal("200.00")));

        // Apartado 4: escritura DOM/StAX y modificaciones con caracteres especiales
        Path xmlDom = Path.of("salida", "reparaciones_dom.xml");
        Path xmlStax = Path.of("salida", "reparaciones_stax.xml");
        escritorXml.escribirConDom(xmlDom, LocalDate.now(), porDom);
        escritorXml.escribirConStax(xmlStax, LocalDate.now(), porStax);

        escritorXml.anadirReparacion(xmlDom, new Reparacion(
                7, "8888XYZ", "Frenos \"Pro\" & <ABS>", new BigDecimal("350.00"), 4));
        escritorXml.actualizarCoste(xmlDom, 1, new BigDecimal("140.00"));
        escritorXml.eliminarReparacion(xmlDom, 5);
        System.out.println("Total reparaciones tras modificar XML: " + lectorXml.leerConDom(xmlDom).size());

        // Apartado 5: conversión a HTML, CSV y JSON
        conversorXml.transformar(xmlDom, Path.of("xslt", "taller-html.xsl"), Path.of("salida", "reparaciones.html"));
        conversorXml.transformar(xmlDom, Path.of("xslt", "taller-csv.xsl"), Path.of("salida", "reparaciones.csv"));
        conversorXml.convertirAJson(xmlDom, Path.of("salida", "reparaciones.json"));
        System.out.println("Conversiones HTML, CSV y JSON generadas en salida/.");

        // Apartado 6: control de errores propios con XML malformado, XXE y coste negativo
        for (String nombreError : List.of(
                "taller-malformado.xml",
                "taller-peligroso.xml",
                "taller-coste-erroneo.xml")) {
            try {
                servicioTaller.cargarReparacionesXml(Path.of("datos", nombreError));
            } catch (ReparacionException e) {
                System.out.println("Error controlado [" + e.getCodigo() + "] en " + nombreError + ": " + e.getMessage());
            }
        }
    }
}