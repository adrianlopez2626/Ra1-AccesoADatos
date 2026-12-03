package ad.ra1;

import ad.ra1.modelo.Reparacion;
import ad.ra1.servicio.ReparacionException;
import ad.ra1.servicio.ServicioTaller;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServicioTallerTest {

    @TempDir
    Path tempDir;

    @Test
    void guardarYCargarReparacionesValidasFunciona() throws Exception {
        ServicioTaller servicio = new ServicioTaller();
        Path xml = tempDir.resolve("taller.xml");
        List<Reparacion> lista = List.of(
                new Reparacion(1, "1234ABC", "Cambio aceite", new BigDecimal("110.00"), 2)
        );

        servicio.guardarReparacionesXml(xml, LocalDate.of(2026, 11, 30), lista);
        List<Reparacion> cargadas = servicio.cargarReparacionesXml(xml);

        assertEquals(1, cargadas.size());
        assertEquals("1234ABC", cargadas.get(0).matricula());
    }

    @Test
    void cargarXmlInexistenteLanzaReparacionException() {
        ServicioTaller servicio = new ServicioTaller();
        Path inexistente = tempDir.resolve("no-existe.xml");

        ReparacionException ex = assertThrows(ReparacionException.class,
                () -> servicio.cargarReparacionesXml(inexistente));
        assertEquals("XML_NO_EXISTE", ex.getCodigo());
    }

    @Test
    void cargarXmlMalformadoLanzaReparacionException() throws Exception {
        ServicioTaller servicio = new ServicioTaller();
        Path roto = tempDir.resolve("roto.xml");
        Files.writeString(roto, "<taller><reparacion id=\"1\"><matricula>1234ABC</taller>");

        ReparacionException ex = assertThrows(ReparacionException.class,
                () -> servicio.cargarReparacionesXml(roto));
        assertEquals("XML_INVALIDO_O_XXE", ex.getCodigo());
    }

    @Test
    void costeNegativoLanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reparacion(1, "1234ABC", "Aceite", new BigDecimal("-10.00"), 1));
    }

    @Test
    void validarReparacionNulaLanzaReparacionException() {
        ServicioTaller servicio = new ServicioTaller();
        ReparacionException ex = assertThrows(ReparacionException.class,
                () -> servicio.validarReparacion(null));
        assertEquals("REP_NULA", ex.getCodigo());
    }

    @Test
    void registrarReparacionDuplicadaLanzaConflictoId() throws Exception {
        ServicioTaller servicio = new ServicioTaller();
        Path xml = tempDir.resolve("taller.xml");
        Reparacion r1 = new Reparacion(1, "1234ABC", "Aceite", new BigDecimal("100.00"), 1);
        servicio.guardarReparacionesXml(xml, LocalDate.of(2026, 11, 30), List.of(r1));

        ReparacionException ex = assertThrows(ReparacionException.class,
                () -> servicio.registrarReparacion(xml, r1));
        assertEquals("CONFLICTO_ID", ex.getCodigo());
    }
}