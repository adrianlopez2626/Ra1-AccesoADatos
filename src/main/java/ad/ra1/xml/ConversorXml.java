package ad.ra1.xml;

import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Reparacion;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ConversorXml {

    private final GestorFicheros gestor = new GestorFicheros();
    private final LectorXml lector = new LectorXml();

    /** Aplica una hoja XSLT (HTML o CSV) al XML de origen y guarda con temporal. */
    public void transformar(Path xml, Path hojaXslt, Path destino)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document origen = XmlSeguro.parsearDom(xml);
        Transformer transformador = XmlSeguro.fabricaTransformer()
                .newTransformer(new StreamSource(hojaXslt.toFile()));

        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(temporal))) {
                transformador.transform(new DOMSource(origen), new StreamResult(out));
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /** Convierte el XML a JSON escapando los textos para mantenerlo válido. */
    public void convertirAJson(Path xml, Path destinoJson)
            throws IOException, XMLStreamException {
        List<Reparacion> reparaciones = lector.leerConStax(xml);
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"reparaciones\": [\n");

        for (int i = 0; i < reparaciones.size(); i++) {
            Reparacion r = reparaciones.get(i);
            sb.append("    {\"id\": ").append(r.id())
                    .append(", \"matricula\": \"").append(escaparJson(r.matricula())).append("\"")
                    .append(", \"servicio\": \"").append(escaparJson(r.servicio())).append("\"")
                    .append(", \"coste\": ").append(r.coste().toPlainString())
                    .append(", \"horas\": ").append(r.horasManoObra())
                    .append("}");
            if (i < reparaciones.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]\n}\n");

        Path temporal = gestor.crearTemporalJuntoA(destinoJson);
        try {
            Files.writeString(temporal, sb.toString(), StandardCharsets.UTF_8);
            gestor.reemplazar(temporal, destinoJson);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /** Escapa comillas, barras y caracteres de control para JSON. */
    public static String escaparJson(String texto) {
        if (texto == null) return "";
        StringBuilder sb = new StringBuilder(texto.length() + 8);
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}