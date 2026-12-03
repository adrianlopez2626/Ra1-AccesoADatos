package ad.ra1;

import ad.ra1.ficheros.AccesoFicheros;
import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Reparacion;
import ad.ra1.xml.ConversorXml;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.SAXParseException;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TallerFicherosXmlTest {

    @TempDir
    Path tempDir;

    @Test
    void gestorCreaYListaDirectorio() throws Exception {
        GestorFicheros gestor = new GestorFicheros();
        Path sub = tempDir.resolve("ordenes/2026");
        gestor.crearDirectorio(sub);
        Files.writeString(sub.resolve("parte.txt"), "ok");

        assertTrue(Files.isDirectory(sub));
        assertEquals(1, gestor.listar(sub).size());
    }

    @Test
    void gestorBloqueaPathTraversal() {
        GestorFicheros gestor = new GestorFicheros();
        Path base = tempDir.resolve("base");
        assertThrows(IllegalArgumentException.class,
                () -> gestor.resolverSeguro(base, "../../etc/passwd"));
    }

    @Test
    void accesoBinarioEscribeLeeYActualizaHoras() throws Exception {
        AccesoFicheros acceso = new AccesoFicheros();
        Path ficheroDat = tempDir.resolve("reparaciones.dat");
        List<Reparacion> datos = List.of(
                new Reparacion(1, "1234ABC", "Aceite", new BigDecimal("120.50"), 2),
                new Reparacion(2, "5678DEF", "Frenos", new BigDecimal("210.00"), 3)
        );

        acceso.escribirBinario(ficheroDat, datos);
        Reparacion leida = acceso.leerRegistro(ficheroDat, 1);
        assertEquals(2, leida.id());
        assertEquals("5678DEF", leida.matricula());
        assertEquals(3, leida.horasManoObra());

        acceso.actualizarHoras(ficheroDat, 1, 5);
        assertEquals(5, acceso.leerRegistro(ficheroDat, 1).horasManoObra());
    }

    @Test
    void accesoBinarioFallaEnIndiceFueraDeRango() throws Exception {
        AccesoFicheros acceso = new AccesoFicheros();
        Path ficheroDat = tempDir.resolve("reparaciones.dat");
        acceso.escribirBinario(ficheroDat, List.of(
                new Reparacion(1, "1234ABC", "Aceite", new BigDecimal("100.00"), 1)
        ));

        assertThrows(IndexOutOfBoundsException.class, () -> acceso.leerRegistro(ficheroDat, 5));
    }

    @Test
    void lectorXmlDomYStaxDevuelvenMismosDatos() throws Exception {
        LectorXml lector = new LectorXml();
        Path xml = tempDir.resolve("taller.xml");
        Files.writeString(xml, """
                <?xml version="1.0" encoding="UTF-8"?>
                <taller fecha="2026-11-30">
                  <reparacion id="1">
                    <matricula>1234ABC</matricula>
                    <servicio>Aceite &amp; filtros</servicio>
                    <coste moneda="EUR">150.00</coste>
                    <horas>2</horas>
                  </reparacion>
                </taller>
                """);

        List<Reparacion> dom = lector.leerConDom(xml);
        List<Reparacion> stax = lector.leerConStax(xml);

        assertEquals(1, dom.size());
        assertEquals(dom, stax);
        assertEquals("Aceite & filtros", dom.get(0).servicio());
    }

    @Test
    void lectorXmlXPathBuscaPorIdYFiltraCoste() throws Exception {
        LectorXml lector = new LectorXml();
        Path xml = tempDir.resolve("taller.xml");
        Files.writeString(xml, """
                <?xml version="1.0" encoding="UTF-8"?>
                <taller fecha="2026-11-30">
                  <reparacion id="10">
                    <matricula>1111AAA</matricula>
                    <servicio>ITV</servicio>
                    <coste moneda="EUR">80.00</coste>
                    <horas>1</horas>
                  </reparacion>
                  <reparacion id="20">
                    <matricula>2222BBB</matricula>
                    <servicio>Distribucion</servicio>
                    <coste moneda="EUR">600.00</coste>
                    <horas>6</horas>
                  </reparacion>
                </taller>
                """);

        assertEquals(10, lector.buscarPorId(xml, 10).id());
        List<Reparacion> caras = lector.filtrarPorCosteMinimo(xml, new BigDecimal("200"));
        assertEquals(1, caras.size());
        assertEquals(20, caras.get(0).id());
    }

    @Test
    void lectorXmlBloqueaXxeConDoctype() throws Exception {
        LectorXml lector = new LectorXml();
        Path xmlPeligroso = tempDir.resolve("xxe.xml");
        Files.writeString(xmlPeligroso, """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE taller [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
                <taller fecha="2026-11-30">
                  <reparacion id="1">
                    <matricula>1234ABC</matricula>
                    <servicio>&xxe;</servicio>
                    <coste moneda="EUR">50.00</coste>
                    <horas>1</horas>
                  </reparacion>
                </taller>
                """);

        assertThrows(SAXParseException.class, () -> lector.leerConDom(xmlPeligroso));
    }

    @Test
    void escritorYConversorGeneranXmlYJsonValidos() throws Exception {
        EscritorXml escritor = new EscritorXml();
        ConversorXml conversor = new ConversorXml();
        Path xml = tempDir.resolve("salida.xml");
        Path json = tempDir.resolve("salida.json");

        escritor.escribirConDom(xml, LocalDate.of(2026, 11, 30), List.of(
                new Reparacion(1, "1234ABC", "Frenos \"Delanteros\" & <Discos>", new BigDecimal("250.00"), 3)
        ));
        escritor.actualizarCoste(xml, 1, new BigDecimal("275.00"));
        conversor.convertirAJson(xml, json);

        String contenidoJson = Files.readString(json);
        assertTrue(contenidoJson.contains("\"coste\": 275.00"));
        assertTrue(contenidoJson.contains("Frenos \\\"Delanteros\\\" & <Discos>"));
    }
}