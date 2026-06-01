package com.game.penrose.mesh;

import java.io.File;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.badlogic.gdx.graphics.Color;



public class MeshLoader {
    private DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    private DocumentBuilder db;
    
    

    public MeshLoader(){
        try {
            db = dbf.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public TileSet loadFromSVG(File file) throws Exception {
        Document doc = db.parse(file);
        
        NodeList polygonNodes = doc.getElementsByTagName("polygon");
        ArrayList<Tile> tileMesh = new ArrayList<>(polygonNodes.getLength());

        for(int i = 0; i < polygonNodes.getLength(); i++){
            Node node = polygonNodes.item(i);
            NamedNodeMap attributes = node.getAttributes();
            
            Tile tile = new Tile(extractPoints(attributes), extractColor(attributes), extractId(attributes));
            tileMesh.add(tile);
            
        }

        return new TileSet(tileMesh);
    }

    private int extractId(NamedNodeMap attributes) throws Exception{
        Node idNode = attributes.getNamedItem("id");
        if (idNode == null) {
            throw new Exception("id attribute not found in polygon element.");
        }
        return Integer.parseInt(idNode.getNodeValue());
    }

    private float[] extractPoints(NamedNodeMap attributes) throws Exception{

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

    private Color extractColor(NamedNodeMap attributes){
        try {
            Node styleNode = attributes.getNamedItem("style");
            String[] splitValues = styleNode.getNodeValue()
                .replaceAll("[\\D+ &&[^\\s]]+", "").trim()
                .split("\\s+");
            
            //TileMeshHelper.displayStringArray(splitValues);
            float[] rgbValues = new float[3];
            for (int i = 0; i < 3; i++) {
                rgbValues[i] = Integer.parseInt(splitValues[i]);
            }

            return new Color(rgbValues[0]/255,rgbValues[1]/255,rgbValues[2]/255, 1);
        } catch (NumberFormatException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (DOMException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (NullPointerException e){
            Node fillNode = attributes.getNamedItem("fill");
            Integer colorInt = Integer.decode(fillNode.getNodeValue());
            // System.out.println(colorInt);
            Color color = new Color(colorInt);
            return color;
        }
        return Color.DARK_GRAY;
    }

    public void saveToSVG(TileSet tileSet){
        Document doc = db.newDocument();
        for(Tile tile : tileSet){
            

            
        }
    }
}
