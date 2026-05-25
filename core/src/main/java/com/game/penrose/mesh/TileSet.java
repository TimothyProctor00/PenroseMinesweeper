package com.game.penrose.mesh;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;

import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class TileSet extends HashSet<Tile> {
    Vector2 position;
    float rotation = 0;
    Polygon boundary;
    private LinkedHashSet<Vector2> boundaryPoints = new LinkedHashSet<>();
    private LinkedHashSet<Tile> boundaryTiles = new LinkedHashSet<>();
    private LinkedHashSet<Vector2> sortedBoundaryPoints = new LinkedHashSet<>();


    public TileSet(Vector2 position, float rotation) {
        super();
        this.position = position;
        this.rotation = rotation;
    }

    public TileSet(Collection<Tile> c) {
        super(c);
        calcAggregatePosition();
    }

    public final void calcAggregatePosition() {
        float[] vertices;

        if (boundary == null) {
            vertices = TileMeshHelper.vectorArrayToFloatArray((Vector2[]) getBoundaryPoints().toArray());
        } else {
            vertices = boundary.getVertices();
        }

        Rectangle rect = (new Polygon(vertices)).getBoundingRectangle();
        this.position = new Vector2(rect.x + rect.width / 2f, rect.y + rect.height / 2f);
    }

    private LinkedHashSet<Vector2> getBoundaryPoints() {
        for (Tile tile : this) {
            Vector2[] points = TileMeshHelper.floatArrayToVectorArray(tile.getVertices());
            int testAngles = 8;
            int numOfBoundaryPoints = 0;

            for (int i = 0; i < points.length; i++) {
                boolean isBoundary = false;

                for (int j = 0; j < testAngles; j++) {
                    Vector2 startPoint = new Vector2(points[i].x + 1, points[i].y);
                    Vector2 testPoint = startPoint.rotateAroundDeg(points[i], j * 360 / testAngles);

                    Tile tileFound = findTileAtPoint(testPoint);
                    if (tileFound == null) {
                        isBoundary = true;
                    }
                }

                if (isBoundary) {
                    boundaryPoints.add(points[i]);
                    numOfBoundaryPoints++;
                }
            }

            if(numOfBoundaryPoints >= 2) 
                boundaryTiles.add(tile);
        }

        return boundaryPoints;
    }

    public boolean isBouandaryPoint(Vector2 point){
        for (Vector2 boundaryPoint : boundaryPoints) {
            if(boundaryPoint.epsilonEquals(point)){
                point = boundaryPoint;
               return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public Polygon calcBoundary() {
        if (boundaryPoints.isEmpty())
            getBoundaryPoints();

        sortBoundaryPoints((LinkedHashSet<Tile>) boundaryTiles.clone(), boundaryPoints.getFirst()); 
        Object[] points = sortedBoundaryPoints.toArray();
        boundary = new Polygon(TileMeshHelper.vectorArrayToFloatArray((Vector2[]) points));
        return boundary;
    }

    private LinkedHashSet<Vector2> sortBoundaryPoints(LinkedHashSet<Tile> tiles, Vector2 point){
        isBouandaryPoint(point);
        sortedBoundaryPoints.add(point);
        if(tiles.isEmpty()) return sortedBoundaryPoints;

        for(Tile tile : tiles){
            Vector2[] verts = tile.getVertVectors();

            for (int i = 0; i < verts.length; i++) {
                if(isBouandaryPoint(verts[i]) && !verts[i].idt(point)){
                    //sortedBoundaryPoints.add(verts[i]);
                    tiles.remove(tile);
                    return sortBoundaryPoints(tiles, verts[i]);
                }
            }
        }
        return sortedBoundaryPoints;
    }

    

    public Tile findTileAtPoint(Vector2 point) {
        for (Tile tile : this) {
            if (tile.contains(point))
                return tile;
        }
        return null;
    }

    public Vector2 translateTo(Vector2 target) {
        return translate(target.sub(position));
    }

    public Vector2 translate(Vector2 vector) {
        for (Tile tile : this) {
            tile.translate(vector.x, vector.y);
        }
        position.add(vector);

        return position;
    }

}
