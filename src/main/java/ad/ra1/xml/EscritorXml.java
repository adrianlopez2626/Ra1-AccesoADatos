package ad.ra1.xml;

import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Reparacion;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class EscritorXml {

    private final GestorFicheros gestor = new GestorFicheros();

    /** Crea un XML nuevo con DOM y guardado seguro mediante temporal. */
    public void escribirConDom(Path destino, LocalDate fecha, List<Reparacion> reparaciones)
            throws IOException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.fabricaDom().newDocumentBuilder().newDocument();
        Element raiz = doc.createElement("taller");
        raiz.setAttribute("fecha", fecha.toString());
        doc.appendChild(raiz);

        for (Reparacion r : reparaciones) {
            raiz.appendChild(crearElementoReparacion(doc, r));
        }

        guardarDomSeguro(doc, destino);
    }

    /** Crea un XML nuevo con StAX (flujo secuencial con poca memoria). */
    public void escribirConStax(Path destino, LocalDate fecha, List<Reparacion> reparaciones)
            throws IOException, XMLStreamException {
        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(temporal))) {
                XMLStreamWriter w = XmlSeguro.fabricaStaxEscritura().createXMLStreamWriter(out, "UTF-8");
                try {
                    w.writeStartDocument("UTF-8", "1.0");
                    w.writeCharacters("\n");
                    w.writeStartElement("taller");
                    w.writeAttribute("fecha", fecha.toString());

                    for (Reparacion r : reparaciones) {
                        w.writeCharacters("\n  ");
                        w.writeStartElement("reparacion");
                        w.writeAttribute("id", Integer.toString(r.id()));

                        campoStax(w, "matricula", r.matricula());
                        campoStax(w, "servicio", r.servicio());

                        w.writeCharacters("\n    ");
                        w.writeStartElement("coste");
                        w.writeAttribute("moneda", "EUR");
                        w.writeCharacters(r.coste().toPlainString());
                        w.writeEndElement();

                        campoStax(w, "horas", Integer.toString(r.horasManoObra()));

                        w.writeCharacters("\n  ");
                        w.writeEndElement();
                    }

                    w.writeCharacters("\n");
                    w.writeEndElement();
                    w.writeEndDocument();
                    w.flush();
                } finally {
                    w.close();
                }
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /** Añade una reparación si su ID no existe ya en el XML. */
    public void anadirReparacion(Path fichero, Reparacion nueva)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.parsearDom(fichero);
        if (buscarElementoPorId(doc, nueva.id()) != null) {
            throw new IllegalArgumentException("Ya existe una reparación con id=" + nueva.id());
        }
        doc.getDocumentElement().appendChild(crearElementoReparacion(doc, nueva));
        guardarDomSeguro(doc, fichero);
    }

    /** Modifica el coste de una reparación existente por su ID. */
    public void actualizarCoste(Path fichero, int id, BigDecimal nuevoCoste)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        if (nuevoCoste == null || nuevoCoste.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El coste no puede ser negativo");
        }
        Document doc = XmlSeguro.parsearDom(fichero);
        Element elem = buscarUnicoPorId(doc, id);
        elem.getElementsByTagName("coste").item(0).setTextContent(nuevoCoste.toPlainString());
        guardarDomSeguro(doc, fichero);
    }

    /** Elimina una reparación existente por su ID. */
    public void eliminarReparacion(Path fichero, int id)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.parsearDom(fichero);
        Element elem = buscarUnicoPorId(doc, id);
        elem.getParentNode().removeChild(elem);
        guardarDomSeguro(doc, fichero);
    }

    private Element crearElementoReparacion(Document doc, Reparacion r) {
        Element e = doc.createElement("reparacion");
        e.setAttribute("id", Integer.toString(r.id()));
        e.appendChild(campoDom(doc, "matricula", r.matricula()));
        e.appendChild(campoDom(doc, "servicio", r.servicio()));

        Element costeElem = campoDom(doc, "coste", r.coste().toPlainString());
        costeElem.setAttribute("moneda", "EUR");
        e.appendChild(costeElem);

        e.appendChild(campoDom(doc, "horas", Integer.toString(r.horasManoObra())));
        return e;
    }

    private Element campoDom(Document doc, String etiqueta, String valor) {
        Element e = doc.createElement(etiqueta);
        // DOM escapa &, <, > y comillas automáticamente al asignar el texto
        e.setTextContent(valor);
        return e;
    }

    private void campoStax(XMLStreamWriter w, String etiqueta, String valor) throws XMLStreamException {
        w.writeCharacters("\n    ");
        w.writeStartElement(etiqueta);
        w.writeCharacters(valor);
        w.writeEndElement();
    }

    private Element buscarElementoPorId(Document doc, int id) {
        NodeList nodos = doc.getElementsByTagName("reparacion");
        int coincidencias = 0;
        Element encontrado = null;
        for (int i = 0; i < nodos.getLength(); i++) {
            Element e = (Element) nodos.item(i);
            if (Integer.toString(id).equals(e.getAttribute("id"))) {
                coincidencias++;
                encontrado = e;
            }
        }
        if (coincidencias > 1) {
            throw new IllegalStateException("ID duplicado en el XML: " + id);
        }
        return encontrado;
    }

    private Element buscarUnicoPorId(Document doc, int id) {
        Element encontrado = buscarElementoPorId(doc, id);
        if (encontrado == null) {
            throw new IllegalArgumentException("No existe reparación con id=" + id);
        }
        return encontrado;
    }

    private void guardarDomSeguro(Document doc, Path destino)
            throws IOException, TransformerException {
        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            Transformer t = XmlSeguro.fabricaTransformer().newTransformer();
            t.setOutputProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

            try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(temporal))) {
                t.transform(new DOMSource(doc), new StreamResult(out));
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}