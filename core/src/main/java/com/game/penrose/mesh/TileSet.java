package com.game.penrose.mesh;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class TileSet extends HashSet<Tile> {

    // private static final Logger log = Logger.getLogger(TileSet.class.getName());
    // private static final Level level = log.getLevel();
    private static final int logLevel = Gdx.app.getLogLevel();
    // LOG.log(System.Logger.Level.DEBUG, msg);
    Vector2 position;
    float rotation = 0;
    public Polygon boundary;
    private LinkedHashSet<Vector2> boundaryPoints = new LinkedHashSet<>();
    private LinkedHashSet<Tile> boundaryTiles = new LinkedHashSet<>();
    private LinkedHashSet<Vector2> sortedBoundaryPoints = new LinkedHashSet<>();

    public TileSet(Vector2 position, float rotation) {
        super();
        this.position = position;
        this.rotation = rotation;
        update();
    }

    public TileSet(Collection<Tile> c) {
        super(c);
        update();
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
        // log.log(Level.FINE, "getting boundary points:");

        for (Tile tile : this) {
            Vector2[] points = TileMeshHelper.floatArrayToVectorArray(tile.getVertices());
            int testAngles = 8;
            int numOfBoundaryPoints = 0;

            // System.out.println(" tile:");
            for (int i = 0; i < points.length; i++) {
                // System.out.println(" " + points[i]);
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

            if (numOfBoundaryPoints >= 2) {
                tile.setColor(Color.WHITE);
                boundaryTiles.add(tile);
            }
        }
        // System.out.println("--------------------------------------------------------");
        // log.log(Level.FINER, () -> "number of boundary points: " +
        // boundaryPoints.size());
        return boundaryPoints;
    }

    public boolean isBouandaryPoint(Vector2 point) {
        for (Vector2 boundaryPoint : boundaryPoints) {
            if (boundaryPoint.epsilonEquals(point)) {
                // point = boundaryPoint;
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public Polygon calcBoundary() {

        if (boundaryPoints.isEmpty())
            getBoundaryPoints();

        Vector2[] firstPointcandidates = boundaryTiles.getFirst().getVertVectors();
        Vector2 firstPoint = null;
        for (int i = 0; i < firstPointcandidates.length; i++) {
            if (isBouandaryPoint(firstPointcandidates[i]))
                firstPoint = firstPointcandidates[i];
        }

        sortBoundaryPoints((LinkedHashSet<Tile>) boundaryTiles.clone(), firstPoint, boundaryTiles.getFirst());
        Object[] pointObjects = sortedBoundaryPoints.toArray();

        Vector2[] points = new Vector2[pointObjects.length];

        for (int i = 0; i < pointObjects.length; i++) {
            points[i] = (Vector2) pointObjects[i];
        }
        // System.out.println(points.length);
        boundary = new Polygon(TileMeshHelper.vectorArrayToFloatArray((Vector2[]) points));
        return boundary;
    }

    private LinkedHashSet<Vector2> sortBoundaryPoints(LinkedHashSet<Tile> tiles, Vector2 point, Tile originalTile) {
        // System.out.println("point: " + point.x + " " + point.y);

        // isBouandaryPoint(point);
        sortedBoundaryPoints.add(point);
        if (tiles.isEmpty())
            return sortedBoundaryPoints;

        for (Tile tile : tiles) {
            Vector2[] tileVertices = tile.getVertVectors();

            // System.out.println(" tile: ");
            for (int i = 0; i < tileVertices.length; i++) {

                // System.out.println(" vertex: " + isBouandaryPoint(tileVertices[i])
                // + " " + !tileVertices[i].idt(point) + " " +
                // originalTile.isVertex(tileVertices[i])
                // + " " + !tile.equals(originalTile) + " " + tileVertices[i]);

                if (isBouandaryPoint(tileVertices[i]) && !tileVertices[i].idt(point)
                        && originalTile.isVertex(tileVertices[i]) && !tile.equals(originalTile)) {

                    // System.out.print(" check one: ");

                    if (isShared(point, boundaryTiles)) {

                        // System.out.print("check two:");
                        sortedBoundaryPoints.add(tileVertices[i]);
                        tiles.remove(originalTile);
                        // System.out.println("\n");
                        return sortBoundaryPoints(tiles, tileVertices[i], tile);
                    }

                }
            }
        }
        return sortedBoundaryPoints;
    }

    private boolean isShared(Vector2 point, Collection<Tile> tiles) {
        int sharingTiles = 0;
        for (Tile tile : tiles) {
            if (tile.isVertex(point)) {
                sharingTiles++;
            }
            if (sharingTiles > 1) {
                break;
            }
        }
        if (sharingTiles > 1) {
            // System.out.print(sharingTiles + " ");
            return true;
        } else {
            // System.out.print(sharingTiles + " ");
            return false;
        }

    }

    public void update() {
        long t1 = System.currentTimeMillis();
        calcBoundary();
        calcAggregatePosition();
        boundary.setOrigin(position.x, position.y);
        Gdx.app.debug("TileSet", "" + (System.currentTimeMillis() - t1));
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
        boundary.translate(vector.x, vector.y);

        return position;
    }

    public void scale(float scalor){

        for (Tile tile : this) {
            Vector2 relativePosition = tile.getCenter().sub(position);
            Vector2 newRelativePosition = relativePosition.scl(scalor);
            Vector2 translation = newRelativePosition.sub(relativePosition);
            tile.translate(translation.x, translation.y);

            tile.scale(scalor);
        }

        boundary.scale(scalor);
    }   

    public void rotate(float degrees){

        for (Tile tile : this) {
            Vector2 tilePosition = tile.getCenter().rotateAroundDeg(position, degrees);
            tile.translateTo(tilePosition);
            tile.rotate(degrees);
        }

        boundary.rotate(degrees);
    }



}
