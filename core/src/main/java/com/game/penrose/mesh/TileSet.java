package com.game.penrose.mesh;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;

import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class TileSet extends HashSet<Tile>{
    Vector2 position;
    float rotation = 0;
    Polygon boundary;
    private ArrayList<Vector2> boundaryPoints = new ArrayList<>();
    private LinkedHashSet<Tile> boundaryTiles = new LinkedHashSet<>();

    public TileSet(Vector2 position, float rotation) {
        super();
        this.position = position;
        this.rotation = rotation;
    }

    public TileSet(Collection<Tile> c){
        super(c);
        calcAggregatePosition();
    }

    public final void calcAggregatePosition(){
        float[] vertices;

        if(boundary == null){
            vertices = TileMeshHelper.vectorArrayToFloatArray((Vector2[]) getBoundaryPoints().toArray());
        } else {
            vertices = boundary.getVertices();
        }

        Rectangle rect = (new Polygon(vertices)).getBoundingRectangle();
        this.position = new Vector2(rect.x + rect.width/2f, rect.y + rect.height/2f);
    }

    public ArrayList<Vector2> getBoundaryPoints(){
        for (Tile tile : this) {
            Vector2[] points = TileMeshHelper.floatArrayToVectorArray(tile.getVertices());
            int testAngles = 8;

            for (int i = 0; i < points.length; i++) {
                for (int j = 0; j < testAngles; j++) {
                    Vector2 startPoint = new Vector2(points[i].x+1,points[i].y);
                    Vector2 testPoint = startPoint.rotateAroundDeg(points[i], j * 360/testAngles);

                    Tile tileFound = findTileAtPoint(testPoint);
                    if(tileFound == null){
                        boundaryPoints.add(points[i]);
                        boundaryTiles.add(tile);
                    }
                }
            }
        }

        return boundaryPoints;
    }

    public Polygon calcBoundary(){
        if(boundaryPoints.isEmpty()) getBoundaryPoints();
        LinkedHashSet<Vector2> orderedPoints = new LinkedHashSet<>(0);
        if(position == null) calcAggregatePosition();

        for(Vector2 point : boundaryPoints){
            position.angleDeg(point);
        }
        
        return null;
    }

    public Tile findTileAtPoint(Vector2 point){
        for (Tile tile : this) {
            if(tile.contains(point)) return tile;
        }
        return null;
    }

    public Vector2 translateTo(Vector2 target){
        return translate(target.sub(position));
    }

    public Vector2 translate(Vector2 vector){
        for (Tile tile : this) {
            tile.translate(vector.x, vector.y);
        }
        position.add(vector);
        
        return position;
    }

    

    
}
