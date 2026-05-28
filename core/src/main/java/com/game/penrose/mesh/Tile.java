package com.game.penrose.mesh;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Tile extends Polygon{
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
                    //System.out.println(point + " = " + vertVectors[i]);
                    return true;
                }
        }

        return false;
    }

    private void update(){
        //System.out.println("updated tile");
        getTransformedVertices();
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

        vertVectors = TileMeshHelper.floatArrayToVectorArray(getVertices());
    }

    private void updateCenter(){
        Rectangle rect = getBoundingRectangle();
        this.center = new Vector2(rect.x + rect.width/2f, rect.y + rect.height/2f);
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
        return position;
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
        return position.cpy();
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
