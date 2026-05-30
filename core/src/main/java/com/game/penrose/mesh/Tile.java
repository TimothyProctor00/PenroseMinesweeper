package com.game.penrose.mesh;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Tile extends Polygon{
    private static final String TAG = Tile.class.getSimpleName();
    private Color color;
    private boolean mined = false;
    private boolean active = true;
    private ArrayList<Tile> neighbors;
    private ArrayList<Tile> adjacent;
    private Vector2 position;
    private Vector2 center;
    private Vector2[] vertVectors;

    public Tile(float[] vertices, Color color){
        super(vertices);
        this.color = color;
        this.position = new Vector2(getX(), getY());

        update();
        //this.setOrigin(center.x, center.y);
        Gdx.app.debug(TAG, "created tile with vertices: " + vertices.length/2 + ", position: " + position + ", center: " + center + ", and origin: " + getOriginX() + "," + getOriginY());

    }

    //TODO update to use set
    public void findNeighbors(ArrayList<Tile> mesh, float searchRange){
        neighbors.clear();
        adjacent.clear();

        for (Tile t : mesh) {
            if (t.getPosition().dst2(position) < searchRange) {
                Vector2[] verts = t.getVertVectors();
                int sharedVertices = 0;

                for (int i = 0; i < verts.length; i++) {
                    for (int j = 0; j < vertVectors.length; j++) {
                        if (vertVectors[j].epsilonEquals(verts[i])) {
                            sharedVertices++;
                            if(!neighbors.contains(t))
                                neighbors.add(t);
                            break;
                        }
                    }

                    //if tile shares 2 points in common its adjacent.
                    if(sharedVertices == 2) {
                        if(!adjacent.contains(t))
                            adjacent.add(t);
                        break;
                    }
                }

            }
        }
        
    }

    public boolean isVertex(Vector2 point){
        
        for (int i = 0; i < vertVectors.length; i++) {
                if(vertVectors[i].epsilonEquals(point)){ 
                    // System.out.println(point + " = " + vertVectors[i]);
                    return true;
                }
        }

        return false;
    }

    private void update(){
        //System.out.println("updated tile");
        //getTransformedVertices();
        updateVertVectors();
        updateCenter();
        this.position = new Vector2(getX(), getY());
        //findNeighbors(neighbors, 200);
    }

    private void updateVertVectors(){
        // float[] verts = getVertices();
        // this.vertVectors = new Vector2[verts.length/2];
        // for (int i = 0; i < vertVectors.length; i++) {
        //     vertVectors[i] = new Vector2(verts[i*2], verts[2*i+1]);
        // }

        vertVectors = TileMeshHelper.floatArrayToVectorArray(getTransformedVertices());
    }

    private void updateCenter(){
        
        if (this.getVertexCount() == 3){
            
            Vector2 A = vertVectors[0];
            Vector2 B = vertVectors[1];
            Vector2 C = vertVectors[2];
            Vector2 AB = new Vector2((B.x - A.x)/2 + A.x, (B.y - A.y)/2 + A.y);
            Vector2 AC = new Vector2((C.x - A.x)/2 + A.x, (C.y - A.y)/2 + A.y);
            Vector2 result = new Vector2();

            Intersector.intersectSegments(B, AC, C, AB, result);
            
            this.center = result;
        } else {
            Rectangle rect = getBoundingRectangle();
            this.center = new Vector2(rect.x + rect.width/2f, rect.y + rect.height/2f);
        }
        
    }

    public void translateTo(Vector2 target) {
        translate(target.sub(position));
    }

    public void translate(Vector2 vector){
        translate(vector.x, vector.y);
    }

    @Override
    public void translate(float x, float y) {
        super.translate(x, y);
        update();
    }

    @Override
    public void scale(float amount) {
        super.scale(amount);
        update();
    }

    @Override
    public void rotate(float degrees) {
        super.rotate(degrees);
        update();
    }

    //TODO override setVertices();

    public Vector2 getPosition() {
        return position.cpy();
    }

    public Vector2[] getVertVectors() {
        return TileMeshHelper.floatArrayToVectorArray(getTransformedVertices());
    }

    public Color getColor() {
        return color;
    }

    public Vector2 getCenter(){
        if (center == null) {
            updateCenter();
        }
        return center.cpy();
    }

    public Element getElement(Document doc){
        Element element = doc.createElement("polygon");
        String points = "";
        for (int i = 0; i < vertVectors.length; i++) {
            points = points + vertVectors[i].x + "," + vertVectors[i].y + " ";

        }
        element.setAttribute("points", points);
        element.setAttribute("style", color.toString());

        return element;
    }


    // @Override
    // public void setVertices(float[] vertices) {
    //     // TODO Auto-generated method stub
    //     super.setVertices(vertices);
    // }

    public void setColor(Color color) {
        this.color = color;
    }
    
}
