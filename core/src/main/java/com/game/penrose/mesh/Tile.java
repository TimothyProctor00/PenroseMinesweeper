package com.game.penrose.mesh;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;

public class Tile extends Polygon{
    private Color color;
    private boolean mined = false;
    private boolean active = true;
    private ArrayList<Tile> neighbors;
    private ArrayList<Tile> adjacent;
    private Vector2 position;
    private Vector2[] vertVectors;


    // public Tile(Vector2[] points){
    //     ArrayList<Float> vertices = new ArrayList<>();
    //     for (int i = 0; i < points.length; i++) {
    //         vertices.add(points[i].x);
    //         vertices.add(points[i].y);
    //     }

    //     Float[] verts = (Float[]) vertices.toArray();
    //     float[] v = new float[verts.length];
    //     for (int i = 0; i < v.length; i++) {
    //         v[i] = verts[i];
    //     }

    //     Tile(v);
    // }

    public Tile(float[] vertices, Color color){
        super(vertices);
        this.color = color;
        this.position = new Vector2(getOriginX(), getOriginY());

        float[] verts = getVertices();
        this.vertVectors = new Vector2[verts.length/2];
        for (int i = 0; i < vertVectors.length; i++) {
            vertVectors[i] = new Vector2(verts[2*1], verts[2*i+1]);
        }
    }

    public void findNeighbors(ArrayList<Tile> mesh, float searchRange){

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
            if(vertVectors[i].idt(point)) return true;
        }

        return false;
    }

    //TODO override setVertices();



    public Vector2 getPosition() {
        return position;
    }

    public Vector2[] getVertVectors() {
        return vertVectors;
    }

    public Color getColor() {
        return color;
    }

    

    

    


    // @Override
    // public void setVertices(float[] vertices) {
    //     // TODO Auto-generated method stub
    //     super.setVertices(vertices);
    // }
    
}
