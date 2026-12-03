package ad.ra1.xml;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class XmlSeguro {

    /** Fábrica DOM segura: prohíbe DOCTYPE para evitar ataques XXE. */
    public static DocumentBuilderFactory fabricaDom() throws ParserConfigurationException {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setXIncludeAware(false);
        f.setExpandEntityReferences(false);
        return f;
    }

    /** Lee y parsea un XML a DOM usando la fábrica segura. */
    public static Document parsearDom(Path fichero) throws IOException, SAXException, ParserConfigurationException {
        try (InputStream in = Files.newInputStream(fichero)) {
            return fabricaDom().newDocumentBuilder().parse(in);
        }
    }

    /** Fábrica StAX segura sin soporte de DTD ni entidades externas. */
    public static XMLInputFactory fabricaStax() {
        XMLInputFactory f = XMLInputFactory.newInstance();
        f.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        f.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        f.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        return f;
    }

    /** Fábrica XPath con procesamiento seguro activado. */
    public static XPathFactory fabricaXPath() throws XPathFactoryConfigurationException {
        XPathFactory f = XPathFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        return f;
    }

    /** Fábrica StAX para escribir XML. */
    public static XMLOutputFactory fabricaStaxEscritura() {
        return XMLOutputFactory.newInstance();
    }

    /** Fábrica XSLT/Transformer segura. */
    public static TransformerFactory fabricaTransformer() {
        TransformerFactory f = TransformerFactory.newInstance();
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        return f;
    }
}