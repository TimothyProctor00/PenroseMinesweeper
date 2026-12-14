package com.game.penrose.mesh;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.game.penrose.color.TilePalette;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;
import com.game.penrose.global.UITools;

public class Tile extends Polygon {
    private static final String TAG = Tile.class.getSimpleName();
    private Color color;
    private final int hash;
    private final boolean boundaryTile;
    private boolean mined = false;
    private boolean active = true;
    private boolean flagged = false;
    private HashSet<Tile> neighbors = new HashSet<>();
    private ArrayList<Tile> adjacent = new ArrayList<>();
    //private Vector2 position;
    private Vector2 center;
    private Vector2[] vertVectors;
    private int colorId = -1;
    private TilePalette palette = null;
    private int nearbyMines = -1;
    private Label label = null;
    private Polygon[] flagView = null;

    public Tile(float[] vertices, Color color, int id) {
        this(vertices,color,id,false);
    }

    public Tile(float[] vertices, Color color, int id, boolean boundaryTile) {
        super(vertices);
        this.boundaryTile = boundaryTile;
        this.color = color;
        // this.id = id;
        //this.position = new Vector2(getX(), getY());
        this.hash = id;
        //this.id = Integer.toString(id);

        update();
        // this.setOrigin(center.x, center.y);
        Gdx.app.debug(TAG,
                "created tile " + this + "  with vertices: " + vertices.length / 2 + "[" + vertices.length + "]"
                        + ", center: " + center + ", and origin: " + getOriginX() + "," + getOriginY());

    }

    

    public boolean isVertex(Vector2 point) {
        for (Vector2 vertVector : vertVectors) {
            if (vertVector.epsilonEquals(point)) {
                return true;
            }
        }
        return false;
    }

    public boolean isAdjacent(Polygon polygon) {
        Vector2[] points = Helper.floatArrayToVectorArray(polygon.getTransformedVertices());
        return isAdjacent(points);
    }

    public boolean isAdjacent(Vector2[] points) {
        int matchCount = 0;
        boolean matchingPointsFound = false;
        boolean falsePositive = false; // when the polygons share more than 1 vertex but no edge.

        for (Vector2 point : points) {
            if (isVertex(point)) {
                matchCount++;
                if (matchingPointsFound)
                    falsePositive = true;
            } else if (matchCount > 0) {
                matchingPointsFound = true;
            }
        }
        // Gdx.app.debug(TAG, "checking adjacency between " + this + " and " + polygon +
        // ", found " + matchCount
        // + " shared vertices");
        return matchCount > 1 && !falsePositive;
    }

    public int getSharedVertexCount(Polygon polygon) {
        Vector2[] points = Helper.floatArrayToVectorArray(polygon.getTransformedVertices());
        int matchCount = 0;
        for (Vector2 point : points) {
            if (isVertex(point)) {
                matchCount++;
            }
        }
        // Gdx.app.debug(TAG, "checking adjacency between " + this + " and " + polygon +
        // ", found " + matchCount
        // + " shared vertices");
        return matchCount;
    }

    public static int getSharedVertexCount(Tile tile, Polygon polygon) {
        Vector2[] points = Helper.floatArrayToVectorArray(polygon.getTransformedVertices());
        int matchCount = 0;
        for (Vector2 point : points) {
            if (tile.isVertex(point)) {
                matchCount++;
            }
        }
        // Gdx.app.debug(TAG, "checking adjacency between " + tile + " and " + polygon +
        // ", found " + matchCount
        // + " shared vertices");
        return matchCount;
    }

    private void update() {
        // System.out.println("updated tile");
        // getTransformedVertices();
        updateVertVectors();
        updateCenter();
        //this.position = new Vector2(getX(), getY());
        // findNeighbors(neighbors, 200);
    }

    private void updateVertVectors() {
        vertVectors = Helper.floatArrayToVectorArray(getTransformedVertices());
    }

    private void updateCenter() {

        // if (this.getVertexCount() == 3) {

        //     Vector2 A = vertVectors[0];
        //     Vector2 B = vertVectors[1];
        //     Vector2 C = vertVectors[2];
        //     Vector2 AB = new Vector2((B.x - A.x) / 2 + A.x, (B.y - A.y) / 2 + A.y);
        //     Vector2 AC = new Vector2((C.x - A.x) / 2 + A.x, (C.y - A.y) / 2 + A.y);
        //     Vector2 result = new Vector2();

        //     Intersector.intersectSegments(B, AC, C, AB, result);

        //     this.center = result;
        // } else {
        //     Rectangle rect = getBoundingRectangle();
        //     this.center = new Vector2(rect.x + rect.width / 2f, rect.y + rect.height / 2f);
        // }

        this.center = getCentroid(new Vector2());

    }

    public static Polygon merge(Polygon poly1, Tile poly2, String poly1Name, String poly2Name) throws Exception {
        Vector2[] poly1Vertices = Helper.floatArrayToVectorArray(poly1.getVertices());
        Vector2[] poly2Vertices = Helper.floatArrayToVectorArray(poly2.getVertices());

        // Gdx.app.debug(TAG, "is clockwise? poly1: " + TileHelper.isClockwise(poly1) +
        // " poly2: " + TileHelper.isClockwise(poly2));

        if (!poly2.isAdjacent(poly1))
            throw new Exception("polygons are not adjacent");

        int sharedVertexCount = getSharedVertexCount(poly2, poly1);
        if (sharedVertexCount == 2) {

            if (Helper.isClockwise(poly1) == Helper.isClockwise(poly2)) {
                List<Vector2> p2 = Arrays.asList(poly2Vertices);
                Collections.reverse(p2);
                poly2Vertices = p2.toArray(new Vector2[poly2Vertices.length]);
            }
        }

        int[] mergeStart = new int[2];
        int[] mergeEnd = new int[2];

        boolean loop;
        int loopCount = 0;
        do {
            mergeStart[0] = -1;
            mergeStart[1] = -1;
            mergeEnd[0] = -1;
            mergeEnd[1] = -1;
            boolean finished = false;
            loop = false;
            // int matchingPointsFound = 0;

            for (int i = 0; i < poly1Vertices.length; i++) {
                boolean found = false;
                for (int j = 0; j < poly2Vertices.length; j++) {
                    if (poly1Vertices[i].idt(poly2Vertices[j])) {
                        found = true;
                        poly1Vertices[i] = poly2Vertices[j]; // allows for contains method later down this function

                        if (finished) { // in the case that the connected section were looking for is cut into two by
                                        // the start and end of the array.
                            // String poly1Str = "";
                            // for (int k = 0; k < poly1Vertices.length; k++) {
                            // poly1Str = poly1Str + k + ": " + poly1Vertices[k] + ", ";
                            // }
                            // Gdx.app.debug(TAG, poly1Str);

                            List<Vector2> poly1List = Arrays.asList(poly1Vertices);
                            Collections.rotate(poly1List, i * -1 + 1);
                            poly1Vertices = poly1List.toArray(new Vector2[poly1Vertices.length]);

                            // poly1Str = "";
                            // for (int k = 0; k < poly1Vertices.length; k++) {
                            // poly1Str = poly1Str + k + ": " + poly1Vertices[k] + ", ";
                            // }
                            // Gdx.app.debug(TAG, poly1Str);

                            loop = true;
                            loopCount++;
                            Gdx.app.debug(TAG, "looping merge to find correct start and end points, rotating poly1 by "
                                    + i + " steps");
                            throw new Exception("merge looped");
                            // break;
                        }
                        // matchingPointsFound++;
                        if (mergeStart[0] == -1) {
                            mergeStart[0] = i;
                            mergeStart[1] = j;
                            // Gdx.app.debug(TAG, "merge start: " + mergeStart[0] + ": " +
                            // poly1Vertices[mergeStart[0]]
                            // + ", " + mergeStart[1] + ": " + poly2Vertices[mergeStart[1]]);
                            break;
                        } else {
                            mergeEnd[0] = i;
                            mergeEnd[1] = j;
                            // Gdx.app.debug(TAG, "merge end: " + mergeEnd[0] + ": " +
                            // poly1Vertices[mergeEnd[0]] + ", "
                            // + mergeEnd[1] + ": " + poly2Vertices[mergeEnd[1]]);
                        }

                    }
                }
                if (loop) {
                    break;
                }

                if ((mergeStart[0] != -1) && !found) {
                    finished = true;
                    // Gdx.app.debug(TAG, "finished finding merge points");
                }

            }
        } while (loop && loopCount < 2); // Prevent infinite loops

        ArrayList<Vector2> poly1List = new ArrayList<>(Arrays.asList(poly1Vertices));
        ArrayList<Vector2> poly2List = new ArrayList<>(Arrays.asList(poly2Vertices));
        ArrayList<Vector2> removeList = new ArrayList<>();

        Gdx.app.debug(TAG,
                "merge start: " + mergeStart[0] + ": " + poly1List.get(mergeStart[0]) + ", " + mergeStart[1] + ": "
                        + poly2List.get(mergeStart[1]) + ", merge end: " + mergeEnd[0] + ": "
                        + poly1List.get(mergeEnd[0]) + ", "
                        + mergeEnd[1] + ": " + poly2List.get(mergeEnd[1]));

        poly2List.removeIf(p -> {
            int index = poly1List.indexOf(p);
            if (!(index == mergeStart[0] || index == mergeEnd[0]) && index != -1) {
                // Gdx.app.debug(TAG, "Removing vertex: " + poly1List.get(index) + " at index: "
                // + index + " from poly1List");
                removeList.add(p);
            }
            if (index != -1) {
                // Gdx.app.debug(TAG, "removing vertex: " + poly1List.get(index) + " at index: "
                // + index + " from poly2List");
            }
            return index != -1;
        });

        // if (poly2List.size() == 0) { // fixes bug

        // }
        Gdx.app.debug(TAG, "poly1List: " + poly1List.size() + ", poly2List: " + poly2List.size() + ", removeList: "
                + removeList.size());

        poly1List.removeAll(removeList);
        Collections.reverse(poly1List);
        poly1List.addAll(poly1List.size() - mergeStart[0] - 1, poly2List);
        float[] origin = { poly1.getOriginX(), poly1.getOriginY() };

        if (origin[0] != 0 || origin[1] != 0) {
            poly1.setOrigin(0, 0);
            poly1.setVertices(Helper
                    .vectorArrayToFloatArray(Arrays.copyOf(poly1List.toArray(), poly1List.size(), Vector2[].class)));
            poly1.setOrigin(origin[0], origin[1]);
        } else {
            poly1.setVertices(Helper
                    .vectorArrayToFloatArray(Arrays.copyOf(poly1List.toArray(), poly1List.size(), Vector2[].class)));
        }

        return poly1;
    }

    public void translateTo(Vector2 target) {
        translate(target.sub(getCenter()));
    }

    public void translate(Vector2 vector) {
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

    // TODO override setVertices();

    @Deprecated
    public Vector2 getPosition() {
        return getCenter();
    }

    public boolean isBoundaryTile() {
        return boundaryTile;
    }

    public Vector2[] getVertVectors() {
        return Helper.floatArrayToVectorArray(getTransformedVertices());
    }

    public Color getColor() {
        if (palette == null)
            return color;
        return palette.getColor(colorId);
    }

    public void setPalette(TilePalette palette) {
        this.palette = palette;
    }

    public Vector2 getCenter() {
        if (center == null) {
            updateCenter();
        }
        return center.cpy();
    }

    public Element getElement(Document doc) {
        Element element = doc.createElement("polygon");
        String points = "";

        for (Vector2 vertVector : vertVectors) {
            points = points + vertVector.x + "," + vertVector.y + " ";
        }
        element.setAttribute("points", points);

        // int colorHex = color.toIntBits();
        // colorHex = (colorHex - 0xff) / 0x100;
        int r = (int) (color.r * 255);
        int g = (int) (color.g * 255);
        int b = (int) (color.b * 255);

        element.setAttribute("fill", "rgb(" + r + "," + g + "," + b + ")");
        element.setAttribute("id", this.getId());

        return element;
    }

    @Deprecated
    public String getId() {
        return "" + hash;
    }

    public TreeSet<Vector2> getVertTree() {
        TreeSet<Vector2> result = new TreeSet<>((Vector2 o1, Vector2 o2) -> {
            Vector2 centerPoint = getCentroid(new Vector2());
            Float o1Angle = (float) Math.toDegrees(Math.atan2(o1.y - centerPoint.y, o1.x - centerPoint.x));
            Float o2Angle = (float) Math.toDegrees(Math.atan2(o2.y - centerPoint.y, o2.x - centerPoint.x));

            if (o1Angle < 0)
                o1Angle += 360;
            if (o2Angle < 0)
                o2Angle += 360;

            // Gdx.app.debug(TAG, "comparing vertices: " + o1 + " with angle: " + o1Angle +
            // " and " + o2 + " with angle: " + o2Angle);
            int compResult = o1Angle.compareTo(o2Angle);
            // if(compResult == 0) Gdx.app.debug(TAG, "comparing vertices: " + o1 + " with
            // angle: " + o1Angle + " and " + o2 + " with angle: " + o2Angle);
            return compResult;
        });

        Vector2[] verts = Helper.floatArrayToVectorArray(getVertices());
        // Gdx.app.debug(TAG, "verts size: " + verts.length);
        result.addAll(Arrays.asList(verts));

        // result.addAll(Arrays.asList(TileHelper.floatArrayToVectorArray(getVertices())));

        return result;
    }

    public Polygon getPoly() {
        var poly = new Polygon(getTransformedVertices());
        var c = getCentroid(new Vector2());
        poly.setOrigin(c.x, c.y);
        return poly;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setColorID(int colorId) {
        this.colorId = colorId;
    }

    @Override
    public String toString() {
        return "Tile: " + hash;
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj.getClass() != getClass()) return false;
        return super.equals(obj);
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean toggleActive(){
        this.active = !this.active;
        return this.active;
    }

    public boolean isMined() {
        return mined;
    }

    public void setMined(boolean mined) {
        this.mined = mined;
    }

    private float getLargestDistanceBetweenVerts() {
        float distance = 0;
        for (Vector2 vert1 : getVertVectors()) {
            for (Vector2 vert2 : getVertVectors()) {
                float d = vert1.dst2(vert2);
                if (d > distance) {
                    distance = d;
                }
            }
        }
        return distance;
    }

    public void findNeighbors(TileGrid tileSet) {
        // if (neighbors.size() > getVertexCount()) return;
        if (!adjacent.isEmpty()) adjacent.clear();

        float d = getLargestDistanceBetweenVerts();
        boolean largeTile = d > TileGrid.GRID_SIZE * 1;


        for (Tile t : tileSet.getSearchSpace(getCenter(), largeTile ? (d > TileGrid.GRID_SIZE * 2) ? 3 : 2 : 1)) {
            if (t == this || neighbors.contains(t)) continue;
            Vector2[] verts = t.getVertVectors();
            int sharedVertices = 0;

            for (Vector2 vert : verts) {
                for (Vector2 vertVector : vertVectors) {
                    if (vertVector.epsilonEquals(vert, 1f)) {
                        sharedVertices++;
                        neighbors.add(t);

                        if (t.area() < Constants.MIN_MINEABLE_SIZE) { // tiles too small for mines act as extensions to other tiles - currently disabled
                            // neighbors.addAll(t.getNeighbors());

                        } else if (largeTile) { // solves potential bug with really big tiles
                            t.addAsNeighbor(this);
                        }
                        break; // ?
                    }
                }
                // if tile shares 2 points in common its adjacent.
                if (sharedVertices == 2) {
                    if (!adjacent.contains(t))
                        adjacent.add(t);
                    break;
                }
            }
        }
    }

    public void addAsNeighbor(Tile t) {
        neighbors.add(t);
    }

    @SuppressWarnings("unchecked")
    public Collection<Tile> getNeighbors() {
        // if (neighbors.isEmpty()) {
        //     findNeighbors(tileSet);
        // }
        return (Collection<Tile>) neighbors.clone();
    }

    public int getNearbyMines() {
        if (nearbyMines == -1 && !neighbors.isEmpty()) {
            nearbyMines = 0;

            for (Tile tile : neighbors) {
                if (tile.isMined()) {
                    nearbyMines++;
                } 
            }
            Gdx.app.debug(TAG + " " + hash, "Found " + nearbyMines + " mines nearby");
        } 
        return nearbyMines;
    }

    public Label getLabel(BitmapFont font, Color color, float scale) {
        if (label == null) {
            label = new Label("" + getNearbyMines(), UITools.SKIN);
            var center = getCenter();
            label.setFontScale(scale);
            
            label.setPosition(center.x + label.getWidth() * scale * .5f, center.y, Align.center);
            label.getStyle().font = font;
            label.getStyle().fontColor = color;
        }

        return label;
    }

    public Polygon[] getFlagView() {
        if (flagView == null) {
            Polygon poly = getPoly(), poly2 = getPoly();
            poly.scale(-.25f);
            poly2.scale(-.5f);

            flagView = new Polygon[] {poly, poly2};
        }


        return flagView;
    }

    

}
