package ad.ra1.xml;

import ad.ra1.modelo.Reparacion;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.xpath.*;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LectorXml {

    /** Lee las reparaciones cargando todo el árbol en memoria (DOM). */
    public List<Reparacion> leerConDom(Path fichero)
            throws IOException, SAXException, ParserConfigurationException {
        Document doc = XmlSeguro.parsearDom(fichero);
        NodeList nodos = doc.getElementsByTagName("reparacion");
        List<Reparacion> lista = new ArrayList<>();
        for (int i = 0; i < nodos.getLength(); i++) {
            lista.add(aReparacion((Element) nodos.item(i)));
        }
        return lista;
    }

    /** Lee las reparaciones avanzando por eventos con StAX. */
    public List<Reparacion> leerConStax(Path fichero) throws IOException, XMLStreamException {
        List<Reparacion> lista = new ArrayList<>();
        try (InputStream entrada = Files.newInputStream(fichero)) {
            XMLStreamReader lector = XmlSeguro.fabricaStax().createXMLStreamReader(entrada);
            try {
                int id = 0;
                String matricula = null;
                String servicio = null;
                BigDecimal coste = null;
                int horas = 0;

                while (lector.hasNext()) {
                    int evento = lector.next();
                    if (evento == XMLStreamConstants.START_ELEMENT) {
                        switch (lector.getLocalName()) {
                            case "reparacion" -> {
                                id = Integer.parseInt(lector.getAttributeValue(null, "id").trim());
                                matricula = null;
                                servicio = null;
                                coste = null;
                                horas = 0;
                            }
                            case "matricula" -> matricula = lector.getElementText().trim();
                            case "servicio" -> servicio = lector.getElementText().trim();
                            case "coste" -> coste = new BigDecimal(lector.getElementText().trim());
                            case "horas" -> horas = Integer.parseInt(lector.getElementText().trim());
                            default -> { /* Ignora otras etiquetas */ }
                        }
                    } else if (evento == XMLStreamConstants.END_ELEMENT
                            && "reparacion".equals(lector.getLocalName())) {
                        lista.add(new Reparacion(id, matricula, servicio, coste, horas));
                    }
                }
            } finally {
                // XMLStreamReader no implementa AutoCloseable, se cierra aquí
                lector.close();
            }
        }
        return lista;
    }

    /** Consulta XPath buscando una reparación por su atributo id. */
    public Reparacion buscarPorId(Path fichero, int idBuscado)
            throws IOException, SAXException, ParserConfigurationException,
            XPathExpressionException, XPathFactoryConfigurationException {
        Document doc = XmlSeguro.parsearDom(fichero);
        XPath xpath = XmlSeguro.fabricaXPath().newXPath();
        Element nodo = (Element) xpath.evaluate(
                "/taller/reparacion[@id='" + idBuscado + "']",
                doc,
                XPathConstants.NODE
        );
        return nodo == null ? null : aReparacion(nodo);
    }

    /** Consulta XPath numérica con variable para filtrar por coste mínimo. */
    public List<Reparacion> filtrarPorCosteMinimo(Path fichero, BigDecimal minimo)
            throws IOException, SAXException, ParserConfigurationException,
            XPathExpressionException, XPathFactoryConfigurationException {
        Document doc = XmlSeguro.parsearDom(fichero);
        XPath xpath = XmlSeguro.fabricaXPath().newXPath();
        // Pasamos el límite como variable XPath ($minCoste) en vez de concatenarlo a mano
        xpath.setXPathVariableResolver(nombre ->
                "minCoste".equals(nombre.getLocalPart()) ? minimo.doubleValue() : null);

        NodeList nodos = (NodeList) xpath.evaluate(
                "/taller/reparacion[number(coste) > $minCoste]",
                doc,
                XPathConstants.NODESET
        );
        List<Reparacion> resultado = new ArrayList<>();
        for (int i = 0; i < nodos.getLength(); i++) {
            resultado.add(aReparacion((Element) nodos.item(i)));
        }
        return resultado;
    }

    private Reparacion aReparacion(Element e) {
        int id = Integer.parseInt(e.getAttribute("id").trim());
        String matricula = textoElemento(e, "matricula");
        String servicio = textoElemento(e, "servicio");
        BigDecimal coste = new BigDecimal(textoElemento(e, "coste"));
        int horas = Integer.parseInt(textoElemento(e, "horas"));
        return new Reparacion(id, matricula, servicio, coste, horas);
    }

    private String textoElemento(Element padre, String etiqueta) {
        return padre.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
    }
}