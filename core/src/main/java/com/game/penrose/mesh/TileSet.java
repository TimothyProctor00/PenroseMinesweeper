package com.game.penrose.mesh;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.game.penrose.color.TilePalette;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;

public final class TileSet extends TileGrid {

    private String TAG = TileSet.class.getSimpleName();
    private Vector2 position;

    public Polygon boundary;
    private final Set<Vector2> boundaryPoints = Collections.synchronizedSet(new LinkedHashSet<>());
    private final LinkedHashSet<Tile> boundaryTiles = new LinkedHashSet<>();
    private final LinkedHashSet<Vector2> sortedBoundaryPoints = new LinkedHashSet<>();

    public TilePalette palette;
    private Vector2 aproxCenter = null;

    // public TileSet(Vector2 position) {
    // super();

    // TAG = TAG + " " + this.hashCode();
    // update();
    // }

    public TileSet(Collection<Tile> c) {
        super(c);
        TAG = TAG + " " + Integer.toHexString(this.hashCode());
        // calcNeighbors();
        // minesweeperPrep(.20625f, findNeighbors()); // TODO extract minechance to
        // constants
        update();
    }

    public final void calcAggregatePosition() {
        float[] vertices;

        if (boundaryPoints.isEmpty()) {
            vertices = Helper.vectorArrayToFloatArray(getBoundaryPoints().toArray(Vector2[]::new));
        } else {
            vertices = Helper.vectorArrayToFloatArray(boundaryPoints.toArray(Vector2[]::new));
        }

        Rectangle rect = (new Polygon(vertices)).getBoundingRectangle();
        this.position = new Vector2(rect.x + rect.width / 2f, rect.y + rect.height / 2f);
    }

    private Set<Vector2> getBoundaryPoints() {
        Gdx.app.debug(TAG, "Scanning boundary points for " + size() + " tiles");

        for (Tile tile : this) {
            Vector2[] points = Helper.floatArrayToVectorArray(tile.getVertices());
            int testAngles = 8;
            int numOfBoundaryPoints = 0;

            // System.out.println(" tile:");
            for (Vector2 point : points) {
                // System.out.println(" " + points[i]);
                int searchSize = 1;
                if (points.length > 10) {
                    searchSize = 2;
                    Gdx.app.debug(TAG, "large polygon, increasing search size");
                }
                boolean isBoundary = false;

                for (int j = 0; j < testAngles; j++) {
                    Vector2 startPoint = new Vector2(point.x + 1, point.y);
                    Vector2 testPoint = startPoint.rotateAroundDeg(point, j * 360 / testAngles);
                    Vector2 testPoint2 = startPoint.rotateAroundDeg(point, j * 360 / testAngles + 1);
                    // Tile tileFound = findTileAtPoint(testPoint);
                    if (findTileAtPoint(testPoint, searchSize) == null
                            && findTileAtPoint(testPoint2, searchSize) == null) {
                        isBoundary = true;
                    }
                }
                if (isBoundary) {
                    boundaryPoints.add(point);
                    numOfBoundaryPoints++;
                }
            }

            if (numOfBoundaryPoints >= 2) {
                // tile.setColor(Color.WHITE);
                boundaryTiles.add(tile);
                // Gdx.app.debug(TAG,
                // "Boundary tile detected: " + tile + " with " + numOfBoundaryPoints + "
                // candidate points");
            }
        }

        Gdx.app.debug(TAG, "Boundary scan complete: " + boundaryPoints.size() + " points, " + boundaryTiles.size()
                + " boundary tiles");
        // System.out.println("--------------------------------------------------------");
        // log.log(Level.FINER, () -> "number of boundary points: " +
        // boundaryPoints.size());
        return boundaryPoints;
    }

    private void findBoundaryPoints() {
        int testPoints = 9;

        Stream<Tile> stream = this.parallelStream();
        stream.forEach((Tile tile) -> {
            if (!tile.isBoundaryTile())
                return;
            var vertices = tile.getVertVectors();
            var aproxCenter = aproxCenter();

            for (Vector2 vert : vertices) {
                Float angle = (float) Math.toDegrees(Math.atan2(vert.y - aproxCenter.y, vert.x - aproxCenter.x));
                for (int i = 0; i < testPoints; i++) {
                    var testPoint = Helper.vectorFromAngleFast(angle + i * (360 / testPoints)).add(vert);
                    var testPoint2 = Helper.vectorFromAngleFast(angle + i * (360 / testPoints) + 1).add(vert);
                    if (findTileAtPoint(testPoint) == null && findTileAtPoint(testPoint2) == null) {
                        boundaryPoints.add(vert);
                        break;
                    }
                }
            }
        });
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

    // @SuppressWarnings("unchecked")
    // public Polygon calcBoundary() throws Exception {

    //     if (boundaryPoints.isEmpty()) {
    //         Gdx.app.debug(TAG, "No cached boundary points found; recalculating boundary");
    //         getBoundaryPoints();
    //     }

    //     if (boundaryTiles.isEmpty()) {
    //         Gdx.app.error(TAG, "Cannot calculate boundary because no boundary tiles were found");
    //         return null;
    //     }

    //     Vector2[] firstPointcandidates = boundaryTiles.getFirst().getVertVectors();
    //     Vector2 firstPoint = null;
    //     for (int i = 0; i < firstPointcandidates.length; i++) {
    //         if (isBouandaryPoint(firstPointcandidates[i])) {
    //             firstPoint = firstPointcandidates[i];
    //         }
    //     }

    //     if (firstPoint == null) {
    //         Gdx.app.error(TAG, "Unable to locate a boundary start point from the first boundary tile");
    //     }

    //     Gdx.app.debug(TAG, "Starting boundary sort from point=" + firstPoint + " using " + boundaryTiles.size()
    //             + " tiles and " + boundaryPoints.size() + " verteces");
    //     sortBoundaryPoints((LinkedHashSet<Tile>) boundaryTiles.clone(), firstPoint, boundaryTiles.getFirst());
    //     Object[] pointObjects = sortedBoundaryPoints.toArray();

    //     Vector2[] points = new Vector2[pointObjects.length];

    //     for (int i = 0; i < pointObjects.length; i++) {
    //         points[i] = (Vector2) pointObjects[i];
    //     }
    //     // System.out.println(points.length);
    //     boundary = new Polygon(Helper.vectorArrayToFloatArray((Vector2[]) points));

    //     Gdx.app.debug(TAG, "Boundary polygon built with " + boundary.getVertexCount() + " vertices");

    //     if (boundary.getVertexCount() != boundaryPoints.size()) {
    //         Gdx.app.debug(TAG,
    //                 "boundary contains wrong number of points using alternative algorithm to calculate boundary");
    //         altBoundaryCalculation();
    //     }

    //     return boundary;
    // }

    // private LinkedHashSet<Vector2> sortBoundaryPoints(LinkedHashSet<Tile> tiles, Vector2 point, Tile originalTile) {
    //     if (point == null) {
    //         Gdx.app.error(TAG, "Boundary sort received a null start point");
    //         return sortedBoundaryPoints;
    //     }

    //     Gdx.app.debug(TAG, "Sorting boundary from point=" + point + " with " + tiles.size() + " remaining tiles");

    //     sortedBoundaryPoints.add(point);
    //     if (tiles.isEmpty())
    //         return sortedBoundaryPoints;

    //     for (Tile tile : tiles) {
    //         Vector2[] tileVertices = tile.getVertVectors();

    //         // System.out.println(" tile: ");
    //         for (int i = 0; i < tileVertices.length; i++) {

    //             // System.out.println(" vertex: " + isBouandaryPoint(tileVertices[i])
    //             // + " " + !tileVertices[i].idt(point) + " " +
    //             // originalTile.isVertex(tileVertices[i])
    //             // + " " + !tile.equals(originalTile) + " " + tileVertices[i]);

    //             if (isBouandaryPoint(tileVertices[i]) && !tileVertices[i].idt(point)
    //                     && originalTile.isVertex(tileVertices[i]) && !tile.equals(originalTile)) {

    //                 // System.out.println(" check one: ");

    //                 if (isShared(point, boundaryTiles)) {

    //                     // System.out.print("check two:");
    //                     sortedBoundaryPoints.add(tileVertices[i]);
    //                     tiles.remove(originalTile);
    //                     // System.out.println("\n");
    //                     return sortBoundaryPoints(tiles, tileVertices[i], tile);
    //                 }

    //             }
    //         }
    //     }

    //     // Gdx.app.error(TAG, "Failed to sort boundary points", new Exception());
    //     return sortedBoundaryPoints;
    // }

    public void calcBoundaryFast() {
        TreeSet<Vector2> sbp = new TreeSet<>((Vector2 o1, Vector2 o2) -> {
            Float angle1 = (float) Math.toDegrees(Math.atan2(o1.y - position.y, o1.x - position.x));
            Float angle2 = (float) Math.toDegrees(Math.atan2(o2.y - position.y, o2.x - position.x));

            return angle1.compareTo(angle2);
        });
        sbp.addAll(boundaryPoints);

        Vector2[] sbpArray = sbp.toArray(new Vector2[sbp.size()]);
        boundary = new Polygon(Helper.vectorArrayToFloatArray(sbpArray));
        position = boundary.getCentroid(position);
        aproxCenter = position;
    }

    // private boolean isShared(Vector2 point, Collection<Tile> tiles) {
    //     int sharingTiles = 0;
    //     for (Tile tile : tiles) {
    //         if (tile.isVertex(point)) {
    //             sharingTiles++;
    //         }
    //         if (sharingTiles > 1) {
    //             break;
    //         }
    //     }
    //     if (sharingTiles > 1) {
    //         // System.out.print(sharingTiles + " ");
    //         return true;
    //     } else {
    //         // System.out.print(sharingTiles + " ");
    //         return false;
    //     }

    // }

    public void update() {
        long t1 = System.currentTimeMillis();
        Gdx.app.debug(TAG, "Update started with " + size() + " tiles and position=" + position);

        try {
            // calcBoundary();
            // altBoundaryCalculation();
            findBoundaryPoints();
            calcAggregatePosition();
            calcBoundaryFast();

            // recalc boundary to get more accerate center
            findBoundaryPoints();
            calcBoundaryFast();
            // calcCenter();
            setOrigin();
        } catch (Exception e) {
            Gdx.app.error(TAG, "error", e);
        }

        Gdx.app.debug(TAG, "Update finished in " + (System.currentTimeMillis() - t1) + " ms; boundary="
                + (boundary == null ? "null" : boundary.getVertices().length + " vertices") + ", center=" + position);
    }

    // private void altBoundaryCalculation() throws Exception {
    // Gdx.app.debug(TAG, "running alternative boundary calculation algorithm.");

    // if (boundaryPoints.isEmpty()) {
    // getBoundaryPoints();
    // }

    // Tile firstTile = findStartingTile();

    // Gdx.app.debug(TAG, "first tile for alt boundary calculation: " + firstTile);
    // boundary = new Polygon(firstTile.getTransformedVertices());

    // LinkedHashSet<Tile> tiles = new LinkedHashSet<>(this);
    // tiles.remove(firstTile);

    // int loops = 0;
    // while (!tiles.isEmpty() && loops < this.size()) {
    // ArrayList<Tile> removeList = new ArrayList<>();

    // for (Tile tile : tiles) {
    // boolean remove = false;

    // if (tile.isAdjacent(boundary)) {
    // Gdx.app.debug(TAG, "Merging tile " + tile + " into boundary");

    // Tile.merge(boundary, tile, "boundary", "" + tile.getId());

    // remove = true;

    // }
    // if (remove) {
    // removeList.add(tile);
    // }
    // }
    // tiles.removeAll(removeList);
    // loops++;
    // }
    // Gdx.app.debug(TAG, "alt boundary calculation finished.");
    // }

    // private Tile findStartingTile() {

    //     for (Tile tile : this) {
    //         Vector2[] vertices = tile.getVertVectors();

    //         if (isBouandaryPoint(vertices[0]) && isBouandaryPoint(vertices[vertices.length - 1])) {
    //             return tile;
    //         }
    //     }

    //     return null;
    // }

    private void setOrigin() {
        Gdx.app.debug(TAG, "Setting origin to center of tileset: " + position);

        if (boundary != null) {
            boundary.setOrigin(position.x, position.y);
        }

        for (Tile tile : this) {
            tile.setOrigin(position.x, position.y);
        }

    }

    public Tile findTileAtPoint(Vector2 point) {
        return findTileAtPoint(point, 1);
    }

    public Tile findTileAtPoint(Vector2 point, int searchSize) {
        // long t1 = System.currentTimeMillis();
        var searchSpace = this.getSearchSpace(point, searchSize);
        for (Tile tile : searchSpace) {
            if (tile.contains(point)) {
                // Gdx.app.debug(TAG, "found tile in " + (System.currentTimeMillis() - t1) +
                // "ms");
                return tile;
            }
        }
        // Gdx.app.debug(TAG, "tile not found (" + (System.currentTimeMillis() - t1) +
        // "ms) searched " + searchSpace.size() + " tiles");
        return null;
    }

    // public void calcNeighbors() {
    // for (Tile tile : this) {
    // tile.findNeighbors(this);
    // }
    // }

    public Vector2 translateTo(Vector2 target) { // TODO refactor
        return translate(target.sub(position));
    }

    public Vector2 translate(Vector2 vector) {
        Gdx.app.debug(TAG, "Translating by " + vector + " from " + position);
        for (Tile tile : this) {
            tile.translate(vector.x, vector.y);
        }

        position.add(vector);
        if (boundary != null) {
            boundary.translate(vector.x, vector.y);
        }

        Gdx.app.debug(TAG, "Translation complete to " + position);
        return position;
    }

    public void scale(float scalor) {

        float vectorScalor = 0;
        if (scalor < 0) {
            vectorScalor = 1 + scalor;
        } else if (scalor > 0) {
            vectorScalor = scalor + 1;
        }
        Gdx.app.debug(TAG, "Scaling by " + scalor + " (" + vectorScalor + ") around " + position);

        // boolean hasLogged = false;

        for (Tile tile : this) {
            tile.scale(scalor);

            // if (!hasLogged) {
            // Gdx.app.debug(TAG,"tilePosition: " + tilePosition + ", relativePosition: " +
            // relativePosition + ", newRelativePosition: " + newRelativePosition + ",
            // translation: " + translation);
            // //Gdx.app.debug(TAG,"tile area: " + tile.area());

            // hasLogged = true;
            // }
        }

        if (boundary != null) {
            boundary.scale(scalor);
        }
        Gdx.app.debug(TAG, "Scale complete at " + position);
    }

    public void rotate(float degrees) {
        Gdx.app.debug(TAG, "Rotating by " + degrees + " degrees around " + position);

        for (Tile tile : this) {
            // Vector2 tilePosition = tile.getPosition().rotateAroundDeg(position, degrees);
            // tile.translateTo(tilePosition);
            tile.rotate(degrees);
        }

        if (boundary != null) {
            boundary.rotate(degrees);
        }
        Gdx.app.debug(TAG, "Rotation complete at " + position);
    }

    public Rectangle getBoundingRectangle() {
        if (boundaryPoints.isEmpty()) {
            getBoundaryPoints();
        }

        Rectangle rect = (new Polygon(
                Helper.vectorArrayToFloatArray(boundaryPoints.toArray(Vector2[]::new))))
                .getBoundingRectangle();

        return rect;
    }

    private Set<Vector2> allVerts() {
        var set = new TreeSet<Vector2>((Vector2 o1, Vector2 o2) -> {
            if (o1.epsilonEquals(o2))
                return 0;
            if (o1.x > o2.x)
                return 1;
            if (o1.x < o2.x)
                return -1;
            if (o1.x == o2.x) {
                if (o1.y > o2.y)
                    return 1;
                if (o1.y < o2.y)
                    return -1;
                return 0;
            }
            return 0;
        });
        for (Tile tile : this) {
            set.addAll(Arrays.asList(tile.getVertVectors()));
        }

        return set;
    }

    private Vector2 aproxCenter() {
        // if(boundary == null) throw new Exception("Attempted to calculate center
        // position before boundary was calculated");
        // boundary.getCentroid(position);
        // position = (new
        // Polygon(Helper.vectorArrayToFloatArray(boundaryPoints.toArray(Vector2[]::new)))).getCentroid(position);

        // Tile tile = this.parallelStream().filter((Tile t) -> {
        // return t.hashCode() == 1;
        // }).findFirst().get();
        // return tile.getCenter();
        if (aproxCenter != null)
            return aproxCenter;

        float minX = 0, minY = 0, maxX = 0, maxY = 0;
        for (Vector2 vert : allVerts()) {
            if (vert.x < minX)
                minX = vert.x;
            if (vert.y < minY)
                minY = vert.y;
            if (vert.x > maxX)
                maxX = vert.x;
            if (vert.y > maxY)
                maxY = vert.x;
        }

        float x = (maxX - minX) / 2 + minX;
        float y = (maxY - minY) / 2 + minY;
        aproxCenter = new Vector2(x, y);

        Gdx.app.log(TAG, "found aprox center: " + aproxCenter);
        return aproxCenter;
    }

    public int layMines(float mineChance, Tile... excludedTiles) {
        int mines = 0;
        var excludedList = Arrays.asList(excludedTiles);
        float c = Math.clamp(mineChance, 0, 1);
        for (Tile tile : this) {
            if (excludedList.contains(tile))
                continue;

            if (Math.random() <= c && tile.area() > Constants.MIN_MINEABLE_SIZE) {
                tile.setMined(true);
                mines++;
            } else {
                tile.setMined(false);
            }
        }
        Gdx.app.log(TAG, "Added " + mines + " mines to " + size() + " tiles.");
        return mines;
    }

    @SafeVarargs
    public final int minesweeperPrep(float mineChance, Consumer<Tile>... consumers) {
        int mines = 0;
        float c = Math.clamp(mineChance, 0, 1);
        for (Tile tile : this) {
            if (Math.random() <= c && tile.area() > Constants.MIN_MINEABLE_SIZE) {
                tile.setMined(true);
                mines++;
            }

            for (Consumer<Tile> consumer : consumers) {
                consumer.accept(tile);
            }
        }
        Gdx.app.log(TAG, "Added " + mines + " mines to " + size() + " tiles.");
        return mines;
    }

    public Consumer<Tile> findNeighbors() { // TODO make independent.
        TileSet tiles = this;
        return new Consumer<Tile>() {
            // TileSet tiles = this;
            @Override
            public void accept(Tile t) {
                t.findNeighbors(tiles);
            }

        };
    }

}
