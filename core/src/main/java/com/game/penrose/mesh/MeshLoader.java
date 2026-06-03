package com.game.penrose.mesh;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.batik.svggen.SVGGraphics2D;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class MeshLoader {
    private DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    private DocumentBuilder db;

    public MeshLoader() {
        try {
            db = dbf.newDocumentBuilder();

        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        }
    }

    public TileSet loadFromSVG(File file) throws Exception {
        Document doc = db.parse(file);

        NodeList polygonNodes = doc.getElementsByTagName("polygon");
        ArrayList<Tile> tileMesh = new ArrayList<>(polygonNodes.getLength());

        for (int i = 0; i < polygonNodes.getLength(); i++) {
            Node node = polygonNodes.item(i);
            NamedNodeMap attributes = node.getAttributes();

            Tile tile = new Tile(extractPoints(attributes), extractColor(attributes), extractId(attributes));
            tileMesh.add(tile);

        }

        return new TileSet(tileMesh);
    }

    private String extractId(NamedNodeMap attributes) throws Exception {
        Node idNode = attributes.getNamedItem("id");
        if (idNode == null) {
            throw new Exception("id attribute not found in polygon element.");
        }
        return idNode.getNodeValue();
    }

    private float[] extractPoints(NamedNodeMap attributes) throws Exception {

        Node points = attributes.getNamedItem("points");
        String[] pointStrings = points.getNodeValue().replaceAll(",", " ").split("\\s+");

        if (!((pointStrings.length % 2) == 0)) {
            throw new Exception("points not extracted properly. array length: " + pointStrings.length);
        }

        float[] vertices = new float[pointStrings.length];
        for (int i = 0; i < pointStrings.length; i++) {
            vertices[i] = Float.parseFloat(pointStrings[i]);
        }

        return vertices;
    }

    private Color extractColor(NamedNodeMap attributes) {
        try {
            Node styleNode = attributes.getNamedItem("style");
            String[] splitValues = styleNode.getNodeValue()
                    .replaceAll("[\\D+ &&[^\\s]]+", "").trim()
                    .split("\\s+");

            // TileMeshHelper.displayStringArray(splitValues);
            float[] rgbValues = new float[3];
            for (int i = 0; i < 3; i++) {
                rgbValues[i] = Integer.parseInt(splitValues[i]);
            }

            return new Color(rgbValues[0] / 255, rgbValues[1] / 255, rgbValues[2] / 255, 1);

        } catch (NumberFormatException e) {
            e.printStackTrace();

        } catch (DOMException e) {
            e.printStackTrace();

        } catch (NullPointerException e) {
            Node fillNode = attributes.getNamedItem("fill");
            Integer colorInt = Integer.decode(fillNode.getNodeValue());
            // System.out.println(colorInt);
            Color color = new Color(colorInt);
            return color;
        }
        return Color.BLACK;
    }

    public void saveToSVG(TileSet tileSet, File file) throws FileNotFoundException, IOException {
        DOMImplementation domImpl = db.getDOMImplementation();

        Document doc = db.newDocument();
        //doc.createElementNS(null, null);
        // doc.setDocumentURI("http://www.w3.org/2000/svg");

        Element svgRoot = doc.createElement("svg");
        Element g = doc.createElement("g");

        Rectangle rect = tileSet.getBoundingRectangle();
        svgRoot.setAttribute("height", "" + rect.height);
        svgRoot.setAttribute("width", "" + rect.width);

        Vector2 center = rect.getCenter(new Vector2());
        float x1 = 0; // center.x - rect.width;
        float y1 = -2 * center.y; //-1 * (center.y - rect.width);

        float x2 = rect.width * 2;   
        float y2 = rect.width * 2;

        svgRoot.setAttribute("viewBox", "" + x1 + " " + y1 + " " + x2 + " " + y2);

        System.out.println(g.getNodeType());

        for (Tile tile : tileSet) {
            g.appendChild(tile.getElement(doc));
        }
        svgRoot.appendChild(g);


        Document docFac = domImpl.createDocument("http://www.w3.org/2000", "svg", null);

        SVGGraphics2D svgGenerator = new SVGGraphics2D(docFac);
        
        
        try (Writer out = Gdx.files.local("assets/output.svg").writer(false)) {
            svgGenerator.stream(svgRoot, out);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
