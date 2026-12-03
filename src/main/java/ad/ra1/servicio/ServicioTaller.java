package ad.ra1.servicio;

import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Reparacion;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;
import ad.ra1.xml.XmlSeguro;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import javax.xml.transform.TransformerException;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

/** Servicio de aplicación para gestionar reparaciones de forma segura. */
public class ServicioTaller {

    private static final Pattern PATRON_MATRICULA = Pattern.compile("^[0-9]{4}[A-Z]{3}$");

    private final GestorFicheros gestor;
    private final LectorXml lectorXml;
    private final EscritorXml escritorXml;

    public ServicioTaller() {
        this(new GestorFicheros(), new LectorXml(), new EscritorXml());
    }

    public ServicioTaller(GestorFicheros gestor, LectorXml lectorXml, EscritorXml escritorXml) {
        this.gestor = gestor;
        this.lectorXml = lectorXml;
        this.escritorXml = escritorXml;
    }

    /** Valida una reparación antes de persistirla. */
    public void validarReparacion(Reparacion r) throws ReparacionException {
        if (r == null) {
            throw new ReparacionException("REP_NULA", "La reparación no puede ser nula.");
        }
        if (r.id() <= 0) {
            throw new ReparacionException("ID_INVALIDO", "El id debe ser mayor que cero: " + r.id());
        }
        if (r.matricula() == null || !PATRON_MATRICULA.matcher(r.matricula().trim().toUpperCase()).matches()) {
            throw new ReparacionException("MATRICULA_INVALIDA",
                    "Matrícula no válida (esperado 1234ABC): " + r.matricula());
        }
        if (r.servicio() == null || r.servicio().isBlank()) {
            throw new ReparacionException("SERVICIO_VACIO", "El servicio no puede estar vacío.");
        }
        if (r.coste() == null || r.coste().compareTo(BigDecimal.ZERO) < 0) {
            throw new ReparacionException("COSTE_INVALIDO", "El coste no puede ser negativo.");
        }
        if (r.horasManoObra() < 0) {
            throw new ReparacionException("HORAS_INVALIDAS", "Las horas no pueden ser negativas.");
        }
    }

    /** Carga y valida todas las reparaciones desde un XML seguro. */
    public List<Reparacion> cargarReparacionesXml(Path rutaXml) throws ReparacionException {
        Path seguro = comprobarFicheroXml(rutaXml);
        try {
            List<Reparacion> lista = lectorXml.leerConDom(seguro);
            for (Reparacion r : lista) {
                validarReparacion(r);
            }
            return lista;
        } catch (IOException e) {
            throw new ReparacionException("IO_XML", "Error de E/S al leer el XML: " + seguro, e);
        } catch (SAXException | ParserConfigurationException | IllegalArgumentException e) {
            // Incluye XML mal formado, bloqueos XXE y valores inválidos al construir el modelo
            throw new ReparacionException("XML_INVALIDO_O_XXE",
                    "XML inválido o con datos no válidos: " + seguro, e);
        }
    }

    /** Busca una reparación por ID usando XPath y traduce fallos a ReparacionException. */
    public Reparacion buscarPorId(Path rutaXml, int id) throws ReparacionException {
        Path seguro = comprobarFicheroXml(rutaXml);
        if (id <= 0) {
            throw new ReparacionException("ID_INVALIDO", "El id buscado debe ser positivo: " + id);
        }
        try {
            Reparacion encontrada = lectorXml.buscarPorId(seguro, id);
            if (encontrada == null) {
                throw new ReparacionException("NO_ENCONTRADA", "No existe reparación con id=" + id);
            }
            return encontrada;
        } catch (IOException | SAXException | ParserConfigurationException
                 | XPathExpressionException | XPathFactoryConfigurationException e) {
            throw new ReparacionException("ERROR_XPATH", "Error al consultar id=" + id + " en " + seguro, e);
        }
    }

    /** Guarda una lista de reparaciones en XML tras validarlas. */
    public void guardarReparacionesXml(Path destino, LocalDate fecha, List<Reparacion> lista)
            throws ReparacionException {
        if (destino == null) {
            throw new ReparacionException("RUTA_NULA", "La ruta de destino es obligatoria.");
        }
        for (Reparacion r : lista) {
            validarReparacion(r);
        }
        try {
            escritorXml.escribirConDom(destino, fecha, lista);
        } catch (IOException | ParserConfigurationException | TransformerException e) {
            throw new ReparacionException("ERROR_ESCRITURA_XML", "No se pudo guardar el XML en " + destino, e);
        }
    }

    /** Añade una reparación validada a un XML existente. */
    public void registrarReparacion(Path rutaXml, Reparacion nueva) throws ReparacionException {
        Path seguro = comprobarFicheroXml(rutaXml);
        validarReparacion(nueva);
        try {
            escritorXml.anadirReparacion(seguro, nueva);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ReparacionException("CONFLICTO_ID", e.getMessage(), e);
        } catch (IOException | SAXException | ParserConfigurationException | TransformerException e) {
            throw new ReparacionException("ERROR_MODIFICAR_XML", "Error al añadir reparación en " + seguro, e);
        }
    }

    /** Comprueba que el XML exista y sea un fichero regular. */
    private Path comprobarFicheroXml(Path ruta) throws ReparacionException {
        if (ruta == null) {
            throw new ReparacionException("RUTA_NULA", "La ruta XML no puede ser nula.");
        }
        Path normalizada = ruta.normalize();
        if (!Files.exists(normalizada) || !Files.isRegularFile(normalizada)) {
            throw new ReparacionException("XML_NO_EXISTE", "No existe el fichero XML: " + normalizada);
        }
        return normalizada;
    }

    /** Permite reutilizar XmlSeguro si se necesita comprobar un flujo StAX. */
    public void comprobarLecturaStax(Path rutaXml) throws ReparacionException {
        Path seguro = comprobarFicheroXml(rutaXml);
        try {
            lectorXml.leerConStax(seguro);
        } catch (IOException | XMLStreamException e) {
            throw new ReparacionException("ERROR_STAX", "Error leyendo con StAX: " + seguro, e);
        }
    }
}