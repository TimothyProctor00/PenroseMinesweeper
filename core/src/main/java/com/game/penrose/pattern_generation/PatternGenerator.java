package com.game.penrose.pattern_generation;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.FloatArray;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileGrid;

public class PatternGenerator {
    private final Circle bounds;
    private String TAG = PatternGenerator.class.getSimpleName();
    private Set<Line> lineSet = Collections.synchronizedSet(new HashSet<>());
    private LinkedHashSet<Tile> tiles = new LinkedHashSet<>();
    // private final ArrayList<Thread> Tilethreads = new ArrayList<>();

    private final NavigableSet<Collision> collisionSet = Collections
            .synchronizedNavigableSet(new TreeSet<>((Collision o1, Collision o2) -> {
                // float errorAprox = Math.ulp(o1.position.x > o1.position.y ? o1.position.x :
                // o1.position.y) * 1;
                // o1.position.epsilonEquals(o2.position, errorAprox)
                if (o1.equals(o2))
                    return 0;
                if (o1.position.x > o2.position.x)
                    return 1;
                if (o1.position.x < o2.position.x)
                    return -1;
                if (o1.position.x == o2.position.x) {
                    if (o1.position.y > o2.position.y)
                        return 1;
                    if (o1.position.y < o2.position.y)
                        return -1;
                    return 0;
                }
                return 0;
            }));
    // private final NavigableSet<RayReference> rayReferenceSet =
    // Collections.synchronizedNavigableSet(new TreeSet<>());
    private final NavigableSet<Collision> finishedCollisions = Collections.synchronizedNavigableSet(new TreeSet<>());

    public PatternGenerator(Circle bounds) {
        this.bounds = bounds;
    }

    public Set<Line> addLineRow(float angle, float offset, float shift, float disorder, int amount) {
        Gdx.app.log(TAG, "adding row of lines: (" + amount + " lines)" + " angle: " + angle + " offset: " + offset
                + " shift: " + shift + " disorder: " + disorder + " bounds: " + bounds);

        for (int i = 0; i < amount; i++) {

            Vector2 lineOrigin = new Vector2(0,
                    (i * offset + (((float) Math.random()) - .5f) * disorder) - (.5f * offset * amount - offset / 2)
                            + shift)
                    .rotateAroundDeg(new Vector2(0, 0), angle);

            Vector2 lineDirection = new Vector2((float) Math.cos(Math.toRadians(angle)),
                    (float) Math.sin(Math.toRadians(angle)));
            Vector2 lineStartPoint = new Vector2();
            Vector2 lineEndPoint = new Vector2();

            if (intersectRayCircle(lineOrigin, lineDirection, bounds, lineStartPoint)
                    && intersectRayCircle(lineOrigin, lineDirection.scl(-1), bounds, lineEndPoint)) {

                // Gdx.app.debug(TAG, "" + (Float.isNaN(lineStartPoint.x) ||
                // Float.isNaN(lineEndPoint.x)));
                if (lineStartPoint.idt(lineEndPoint) || Float.isNaN(lineStartPoint.x) || Float.isNaN(lineEndPoint.x))
                    continue;

                Line line = new Line(new Vector2(lineStartPoint.x, lineStartPoint.y),
                        new Vector2(lineEndPoint.x, lineEndPoint.y), angle);
                lineSet.add(line);
                Gdx.app.debug(TAG, "added line: start: " + lineStartPoint + " end: " + lineEndPoint + " angle: "
                        + line.getAngle());

                if (line.getAngle() != angle)
                    try {
                        throw new Exception("error angle mismatch lineAngle: " + line.getAngle() + " angle: " + angle);
                    } catch (Exception ex) {
                        System.getLogger(PatternGenerator.class.getName()).log(System.Logger.Level.ERROR, (String) null,
                                ex);
                    }
            }
        }
        Gdx.app.log(TAG, "created " + lineSet.size() + " lines");

        return lineSet;
    }

    public void addLineGrid(int folds, float twist, float offset, float disorder, int amount) {
        Gdx.app.log(TAG, "adding grid of lines:" + " folds: " + folds + " angle: " + twist + " offset: " + offset
                + " disorder: " + disorder + " amount: " + amount);
        float angleInterval = 180 / folds;
        for (int i = 0; i < folds; i++) {
            addLineRow(angleInterval * i + twist, offset, 0, disorder, amount);
        }
    }

    private void cullDuplicateCollisions() {
        Gdx.app.log(TAG, "Looking for duplicate collisions.");
        int dupsFound = 0;

        for (Line line : lineSet) {
            Map<Line, Collision> intersectedLines = new HashMap<>();
            Set<Collision> cols = new HashSet<>(line.collisions);

            for (Collision col : cols) {
                for (Line line2 : col.lines) {
                    if (line2 != line) {

                        if (!intersectedLines.keySet().contains(line2))
                            intersectedLines.put(line2, col);
                        else {

                            var col2 = intersectedLines.get(line2);
                            Collision removed = null;
                            if (col2.lines.size() > col.lines.size()) {
                                removed = col;
                            } else
                                removed = col2;

                            Gdx.app.debug(TAG, "Removing duplicate collision: " + removed.position);
                            collisionSet.remove(removed);
                            line.collisions.remove(removed);
                            line2.collisions.remove(removed);
                            dupsFound++;
                        }
                    }
                }
            }
        }

        Gdx.app.log(TAG, dupsFound + " duplicate collisions found and removed.");
        // if (dupsFound > 0)
        // cullDuplicateCollisions();
    }

    public void colide() { // TODO create thread dispatcher class that manages and limits number of threads
        long t1 = System.currentTimeMillis();

        if (collisionSet.size() > 0) {
            collisionSet.clear();
        }

        Set<Line> lines = new HashSet<>(lineSet);
        Set<Thread> threads = new HashSet<>();
        Gdx.app.log(TAG, "colliding " + lines.size() + " lines");

        lines.removeIf(line -> {
            for (Line line2 : lines) {
                // Thread thread = new Thread(() -> {
                // if(line.direction.hasSameDirection(line2.direction)) continue;
                if (line.getAngle() == line2.getAngle())
                    continue;
                Vector2 intersection = new Vector2();

                if (Intersector.intersectSegments(line.start, line.end, line2.start, line2.end, intersection)) {
                    Collision collision = findOrCreateNew(collisionSet, new Collision(intersection));

                    collision.lines.add(line);
                    collision.lines.add(line2);
                    line.collisions.add(collision);
                    line2.collisions.add(collision);

                    Gdx.app.debug(TAG,
                            "found collision at: " + collision.position + " between line1: " + line.start + " to "
                                    + line.end + " and line2: " + line2.start + " to " + line2.end);
                    // Gdx.app.debug(TAG, "line1 collisions: " + line.collisions.size() + " line2
                    // collisions: "
                    // + line2.collisions.size() + " collision lines: " + collision.lines.size());

                }
                // });
                // thread.start();
                // threads.add(thread);
            }
            // do {
            // threads.removeIf(thread -> {
            // return !thread.isAlive();
            // });
            // } while (!threads.isEmpty());

            return true;
        });
        cullDuplicateCollisions();

        Gdx.app.log(TAG, "Collision calculations finished, found: " + collisionSet.size() + " collisions ("
                + (System.currentTimeMillis() - t1) + "ms)");
    }

    
    // public boolean constrainUneven(int lower, int upper) {
    //     if (collisionSet.size() < lower)
    //         return false;
    //     if (collisionSet.size() <= upper)
    //         return true;
    //     long t1 = System.currentTimeMillis();
    //     int initialSize = collisionSet.size();
    //     Gdx.app.log(TAG, "Constraining number of collisions to " + upper + " (currently " + initialSize + ")");

    //     int i = 0;
    //     do {
    //         i++;
    //         Stream<Collision> stream = collisionSet.stream().sorted((Collision o1, Collision o2) -> {
    //             Float dst1 = Math.abs(o1.position.dst2(0, 0));
    //             Float dst2 = Math.abs(o2.position.dst2(0, 0));

    //             return dst2.compareTo(dst1);
    //         });
    //         @SuppressWarnings("Convert2Diamond")
    //         var removeList = Collections.synchronizedList(new ArrayList<Collision>());
    //         stream.forEach((Collision col) -> {
    //             boolean edgeCol = true;
    //             for (Line line : col.lines) {
    //                 if (line.collisions.first() != col && line.collisions.last() != col)
    //                     edgeCol = false;
    //             }

    //             if (edgeCol) {
    //                 for (Line line : col.lines) {
    //                     line.collisions.remove(col);
    //                 }
    //                 removeList.add(col);
    //             }
    //         });
    //         // collisionSet.removeAll(removeList);
    //         removeList.forEach((Collision col) -> {
    //             if (collisionSet.size() > upper) {
    //                 collisionSet.remove(col);
    //             }
    //         });

    //     } while (collisionSet.size() > upper && i < 5);

    //     Gdx.app.log(TAG, "Removed " + (initialSize - collisionSet.size()) + " collisions, number of collisions is now "
    //             + collisionSet.size() + " (" + (System.currentTimeMillis() - t1) + "ms)");

    //     return true;
    // }

    public boolean constrainUneven(int lower, int upper) {
        if (collisionSet.size() < lower)
            return false;
        if (collisionSet.size() <= upper)
            return true;
        long t1 = System.currentTimeMillis();
        int initialSize = collisionSet.size();
        Gdx.app.log(TAG, "Constraining number of collisions to " + upper + " (currently " + initialSize + ")");

        TreeSet<Collision> cols = new TreeSet<>((Collision o1, Collision o2) -> {
            Float dst1 = Math.abs(o1.position.dst2(0, 0));
            Float dst2 = Math.abs(o2.position.dst2(0, 0));
            int result = dst2.compareTo(dst1);

            //if(result == 1) result = o1.compareTo(o2);

            return result;
        });

        cols.addAll(collisionSet);

        while (collisionSet.size() > upper) {
            var removed = cols.removeFirst();
            for (Line line : removed.lines) {
                line.collisions.remove(removed);
            }
            collisionSet.remove(removed);
        }

        Gdx.app.log(TAG, "Removed " + (initialSize - collisionSet.size()) + " collisions, number of collisions is now "
                + collisionSet.size() + " (" + (System.currentTimeMillis() - t1) + "ms)");

        return true;
    }

    public boolean constrain(int lower, int upper) {
        if (collisionSet.size() < lower)
            return false;
        if (collisionSet.size() <= upper)
            return true;
        long t1 = System.currentTimeMillis();
        int initialSize = collisionSet.size();
        Gdx.app.log(TAG, "Constraining number of collisions to " + upper + " (currently " + initialSize + ")");

        TreeSet<Collision> cols = new TreeSet<>((Collision o1, Collision o2) -> {
            Float dst1 = Math.abs(o1.position.dst2(0, 0));
            Float dst2 = Math.abs(o2.position.dst2(0, 0));
            int result = dst2.compareTo(dst1);

            if(result == 1) result = o1.compareTo(o2);

            return result;
        });
        cols.addAll(collisionSet);

        int target = lower; //(lower + upper) / 2;
        //int i = 0;
        float radius = -1;
        // for (Collision col : cols) {
        //     i++;

        //     if (i == target) {
        //         radius = Vector2.Zero.dst(col.position);
                
        //         break;
        //     }
        // }
        while (cols.size() > target) { 
            cols.removeFirst();
        }
        radius = Vector2.Zero.dst(cols.pollFirst().position) ;
        
        Gdx.app.log(TAG,"determined circle radius: " + radius + " target: " + target);

        Circle circle = new Circle(Vector2.Zero, radius);
        collisionSet.removeIf((Collision col) -> {
            if (!circle.contains(col.position)) {
                for (Line line : col.lines) {
                    line.collisions.remove(col);
                }
                //Gdx.app.log(TAG, "removing: " + col.position + " distance from center: " + Vector2.Zero.dst(col.position));
                return true;
            }
            return false;
        });
        
        Gdx.app.log(TAG, "Removed " + (initialSize - collisionSet.size()) + " collisions, number of collisions is now "
                + collisionSet.size() + " (" + (System.currentTimeMillis() - t1) + "ms)");

        return constrainUneven(lower, upper);
    }

    private static <T> T findOrCreateNew(NavigableSet<T> set, T a) {
        var testItem = set.floor(a);
        if (testItem == null) {
            set.add(a);
            return a;
        }
        if (a.equals(testItem)) {
            return testItem;
        }
        set.add(a);
        return a;
    }

    private static boolean intersectRayCircle(Vector2 origin, Vector2 direction, Circle circle, Vector2 intersection) {
        if (Constants.PRECISE_COLL_CALCULATIONS)
            return intersectRayCirclePrecise(origin, direction, circle, intersection);
        if (!circle.contains(origin))
            return false;

        Vector2 center = new Vector2(circle.x, circle.y);
        float len = direction.dot(circle.x - origin.x, circle.y - origin.y);
        float dst2 = center.dst2(origin.x + direction.x * len, origin.y + direction.y * len);
        float r2 = circle.radius * circle.radius;

        if (intersection != null) {
            intersection.set(direction).scl(len - (float) Math.sqrt(r2 - dst2)).add(origin);
        }

        return !(intersection.x == Float.NaN || intersection.y == Float.NaN);
    }

    private static boolean intersectRayCirclePrecise(Vector2 origin, Vector2 direction, Circle circle,
            Vector2 intersection) {
        if (!circle.contains(origin))
            return false;

        var bigOrigin = Helper.vectorToBigDecimals(origin);
        var bigdir = Helper.vectorToBigDecimals(direction);
        BigDecimal[] bigCir = { new BigDecimal(circle.x), new BigDecimal(circle.y) };

        BigDecimal len = Helper.bigDot(bigdir[0], bigdir[1], bigCir[0].subtract(bigOrigin[0]),
                bigCir[1].subtract(bigOrigin[1]));
        BigDecimal dst2 = Helper.bigDst2(bigCir[0], bigCir[1], bigdir[0].multiply(len).add(bigOrigin[0]),
                bigdir[1].multiply(len).add(bigOrigin[1]));
        BigDecimal r = new BigDecimal(circle.radius);
        BigDecimal r2 = r.multiply(r);

        if (intersection != null) {
            var scalor = len.subtract(r2.subtract(dst2).sqrt(new MathContext(7)));
            intersection.set(direction).scl(scalor.floatValue()).add(origin);
        }

        return !(intersection.x == Float.NaN || intersection.y == Float.NaN);
    }

    public TileGrid createTileSet() throws Exception {
        Long t1 = System.currentTimeMillis();
        Gdx.app.log(TAG, "Creating tileset from collisions");

        Collision firstCollision = collisionSet.ceiling(new Collision(Vector2.Zero));
        if (firstCollision == null)
            firstCollision = collisionSet.floor(new Collision(Vector2.Zero));

        Gdx.app.debug(TAG, "creating tile for first collision: " + firstCollision.position);
        createTile(firstCollision, 100, Vector2.Zero, Vector2.Zero, null, null, Vector2.Zero, Vector2.Zero, 0);
        Gdx.app.log(TAG, "tile set created in: " + (System.currentTimeMillis() - t1) + "ms");

        return new TileGrid(tiles);
    }

    private void createTile(Collision collision, float sideLength, Vector2 point1, Vector2 point2, Tile lastTile,
            Collision lastCollision, Vector2 point3, Vector2 point4, int retries)
            throws Exception {
        Gdx.app.debug(TAG, "\n  creating tile for collision: " + collision.position + " with angles: "
                + collision.getAngles().length + " point1: " + point1 + " point2: " + point2);

        if (collision.getAngles().length < 4)
            return;
        if (retries > 3) {
            Gdx.app.debug(TAG, "too many failed attempts, skipping tile");
            // throw new Exception();
            return;
        }

        // Thread thread = new Thread( () -> {

        Float[] angles = collision.getAngles();
        Gdx.app.debug(TAG, "angles for collision: " + Helper.arrayContents(angles));
        Vector2 startPoint = point1;
        boolean revWinding = false;
        boolean retry;

        Vector2[] verts = new Vector2[angles.length];
        int attempt = 0;
        int rotations = 0;

        do {
            retry = false;
            boolean hasPoint1 = false;
            boolean hasPoint2 = false;
            var currentPoint = startPoint;

            if (rotations > angles.length) {
                return;
                // throw new Exception("too many attempts to create tile for collision: " +
                // collision.position);
            }

            attempt++;
            if (attempt > 4) {
                var angleList = Arrays.asList(angles);
                Collections.rotate(angleList, 1);
                angles = angleList.toArray(new Float[angles.length]);
                Gdx.app.debug(TAG, "too many attempts to create tile for collision, rotating and trying again");
                attempt = 0;
                rotations++;
                // throw new Exception("too many attempts to create tile for collision: " +
                // collision.position);
            }

            for (int i = 0; i < angles.length; i++) {
                verts[i] = currentPoint;

                if (point1.epsilonEquals(currentPoint, .0001f)) {
                    hasPoint1 = true;
                    verts[i] = point1;
                }
                if (point2.epsilonEquals(currentPoint, .0001f)) {
                    hasPoint2 = true;
                    verts[i] = point2;
                }

                Vector2 angleVector;
                if (!revWinding) {
                    angleVector = Helper.vectorFromAngle(angles[i]); // new Vector2(MathUtils.cosDeg(angles[i]),
                                                                     // MathUtils.sinDeg(angles[i]));
                } else {
                    angleVector = Helper.vectorFromAngle(angles[angles.length - 1 - i]); // new
                                                                                         // Vector2(MathUtils.cosDeg(angles[angles.length
                                                                                         // - 1 - i]),
                                                                                         // MathUtils.sinDeg(angles[angles.length
                                                                                         // - 1 - i]));
                }

                Vector2 nextpoint = angleVector.scl(sideLength).add(currentPoint);
                currentPoint = nextpoint;
            }

            boolean intersect = false;
            if (lastTile != null) {
                var poly = lastTile.getPoly();
                poly.scale(-.01f);
                intersect = Intersector.intersectPolygons(new FloatArray(poly.getTransformedVertices()),
                        new FloatArray(Helper.vectorArrayToFloatArray(verts)));
            }

            if (lastTile != null) {
                if (!hasPoint1 || !hasPoint2) {
                    Gdx.app.debug(TAG, "failed check: " + hasPoint1 + " " + hasPoint2 + " verts: "
                            + Helper.arrayContents(verts));

                    if (startPoint == point1)
                        startPoint = point2;
                    else
                        startPoint = point1;

                    if (intersect) {
                        // revWinding = !revWinding;
                        Gdx.app.debug(TAG,
                                "retrying tile creation with reversed winding and points swapped, intersected: "
                                        + intersect);
                    } else {
                        Gdx.app.debug(TAG,
                                "retrying tile creation with points swapped, intersected: " + intersect);
                    }

                    retry = true;
                } else if (intersect) {
                    revWinding = !revWinding;
                    retry = true;
                    Gdx.app.debug(TAG,
                            "retrying tile creation with reversed winding, timesIntersected: " + intersect);
                }
            }

        } while (retry);

        Tile tile = new Tile(Helper.vectorArrayToFloatArray(verts), Color.CYAN, tiles.size() + 1,
                isBoundary(collision));

        if (lastCollision != null && lastTile != null) { // test if tile placed on wrong side
            float tileAngles = Helper.getAngle(tile.getCentroid(new Vector2()), lastTile.getCentroid(new Vector2()));
            float collisionAngles = Helper.getAngle(collision.position, lastCollision.position);

            if (Math.abs(tileAngles - collisionAngles) > 90 && Math
                    .abs(Helper.normalizeAngle(tileAngles + 90) - Helper.normalizeAngle(collisionAngles + 90)) > 90) {
                Gdx.app.debug(TAG, "Tile placed on wrong, side retrying tile creation, angle between tiles: "
                        + tileAngles + " angle between collisions: " + collisionAngles);

                // System.gc();
                createTile(collision, sideLength, point3, point4, lastTile, lastCollision, point1, point2, retries + 1);
                return;
            }
        }

        tiles.add(tile);
        finishedCollisions.add(collision);

        for (Line line : collision.lines) {
            Collision next = line.collisions.higher(collision);
            Collision prev = line.collisions.lower(collision);

            Vector2 nextPoint1 = null, nextPoint2 = null, prevPoint1 = null, prevPoint2 = null;
            var lineAngle = normalizeAngle(line.getAngle() + 90);
            var revLineAngle = normalizeAngle(line.getAngle() - 90);

            for (int i = 0; i < verts.length; i++) {
                int j = (i + 1) == verts.length ? 0 : i + 1;
                float angle;

                if (!revWinding) {
                    angle = angles[i];
                } else {
                    angle = angles[angles.length - 1 - i];
                }

                if (angle == lineAngle) {
                    nextPoint1 = verts[i];
                    nextPoint2 = verts[j];
                    // if (nextPoint1 != null) Gdx.app.debug(TAG, "found next points for line angle:
                    // " + line.getAngle() + " point1: " + nextPoint1 + " point2: " + nextPoint2 + "
                    // lineAngle: " + lineAngle + " angle: " + angle);
                } else if (angle == revLineAngle) {
                    prevPoint1 = verts[i];
                    prevPoint2 = verts[j];
                    // if (prevPoint1 != null) Gdx.app.debug(TAG, "found prev points for line angle:
                    // " + line.getAngle() + " point1: " + prevPoint1 + " point2: " + prevPoint2 + "
                    // revLineAngle: " + revLineAngle + " angle: " + angle);
                }
            }

            try {
                if (next != null && !finishedCollisions.contains(next)) {
                    Gdx.app.debug(TAG, "(next collision) creating tile for line angle: " + line.getAngle());

                    if (line.getAngle() <= 90 || revWinding) {
                        createTile(next, sideLength, nextPoint1, nextPoint2, tile, collision, prevPoint1, prevPoint2,
                                0);
                    } else {
                        Gdx.app.debug(TAG, "inverted");
                        createTile(next, sideLength, prevPoint1, prevPoint2, tile, collision, nextPoint1, nextPoint2,
                                0);
                    }
                }
            } catch (StackOverflowError e) {
                //Gdx.app.error(TAG, "Stack over flow, skipping tile");
            }

            try {
                if (prev != null && !finishedCollisions.contains(prev)) {
                    Gdx.app.debug(TAG, "(prev collision) creating tile for line angle: " + line.getAngle());

                    if (line.getAngle() <= 90 || revWinding) {
                        createTile(prev, sideLength, prevPoint1, prevPoint2, tile, collision, nextPoint1, nextPoint2,
                                0);
                    } else {
                        Gdx.app.debug(TAG, "inverted");
                        createTile(prev, sideLength, nextPoint1, nextPoint2, tile, collision, prevPoint1, prevPoint2,
                                0);
                    }
                }
            } catch (StackOverflowError e) {
                //Gdx.app.error(TAG, "Stack over flow, skipping tile");
            }

        }
        // });
        // thread.start();

        // while (thread.isAlive()) {}

    }

    private boolean isBoundary(Collision collision) {
        boolean result = false;
        for (var line : collision.lines) {
            if (line.collisions.first().equals(collision) || line.collisions.last().equals(collision)) {
                result = true;
            }
        }
        return result;
    }

    private String getAngleOfVerts(Vector2[] verts, Vector2 center) {
        String result = "";

        for (int i = 0; i < verts.length; i++) {
            // float angle = verts[i].angleDeg(centroid);
            float angle = (float) Math.toDegrees(Math.atan2(verts[i].y - center.y, verts[i].x - center.x));
            if (angle < 0)
                angle += 360;

            result += "|" + angle + "| ";
        }
        return result;
    }

    private static float normalizeAngle(float angle) {
        if (angle < 0)
            return angle + 360;
        if (angle >= 360)
            return angle - 360;
        return angle;
    }

    public NavigableSet<Collision> getCollisions() {
        return collisionSet;
    }

    // public NavigableSet<RayReference> getRayReferenceSet() {
    // return rayReferenceSet;
    // }

    public Set<Line> getLineSet() {
        return lineSet;
    }

}
