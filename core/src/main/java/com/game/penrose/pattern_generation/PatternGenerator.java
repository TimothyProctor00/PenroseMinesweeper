package com.game.penrose.pattern_generation;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.FloatArray;
import com.game.penrose.helpers.Helper;
import com.game.penrose.mesh.Tile;

public class PatternGenerator {
    private String TAG = PatternGenerator.class.getSimpleName();
    private Set<Line> lineSet = Collections.synchronizedSet(new HashSet<>());
    private LinkedHashSet<Tile> tiles = new LinkedHashSet<>();
    // private final ArrayList<Thread> Tilethreads = new ArrayList<>();

    private final NavigableSet<Collision> collisionSet = Collections
            .synchronizedNavigableSet(new TreeSet<>((Collision o1, Collision o2) -> {
                // if (o1.position == null)
                // return -1;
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
    private final NavigableSet<RayReference> rayReferenceSet = Collections.synchronizedNavigableSet(new TreeSet<>());
    private final NavigableSet<Collision> finishedCollisions = Collections.synchronizedNavigableSet(new TreeSet<>());

    public PatternGenerator() {

    }

    public Set<Line> addLineRow(float angle, float offset, float shift, float disorder, int amount,
            Circle bounds) {
        Gdx.app.debug(TAG, "adding row of lines: (" + amount + " lines)" + " angle: " + angle + " offset: " + offset
                + " shift: " + shift + " disorder: " + disorder + " bounds: " + bounds);

        for (int i = 0; i < amount; i++) {

            Vector2 lineOrigin = new Vector2(0,
                    (i * offset + (((float) Math.random()) - .5f) * disorder) - (.5f * offset * amount - offset / 2)
                            + shift)
                    .rotateAroundDeg(new Vector2(0, 0), angle);

            Vector2 lineDirection = new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle));
            Vector2 lineStartPoint = new Vector2(); // = lineOrigin.mulAdd(lineDirection, -4000);
            Vector2 lineEndPoint = new Vector2(); // = lineOrigin.mulAdd(lineDirection, 4000);

            // Gdx.app.debug(TAG, "adding line: origin: " + lineOrigin + " direction: " +
            // lineDirection + " ray: " + ray
            // + " reverseRay: " + reverseRay);

            // Gdx.app.debug(TAG, "" + intersectRayCircle(lineOrigin, lineDirection, bounds,
            // lineStartPoint) + " " + intersectRayCircle(lineOrigin, lineDirection.scl(-1),
            // bounds, lineEndPoint));

            if (intersectRayCircle(lineOrigin, lineDirection, bounds, lineStartPoint)
                    && intersectRayCircle(lineOrigin, lineDirection.scl(-1), bounds, lineEndPoint)) {

                Line line = new Line(new Vector2(lineStartPoint.x, lineStartPoint.y),
                        new Vector2(lineEndPoint.x, lineEndPoint.y));
                lineSet.add(line);
                Gdx.app.debug(TAG, "added line: start: " + lineStartPoint + " end: " + lineEndPoint + " angle: "
                        + line.getAngle());

                if (line.getAngle() != angle)
                    try {
                        throw new Exception("error angle mismatch");
                    } catch (Exception ex) {
                        System.getLogger(PatternGenerator.class.getName()).log(System.Logger.Level.ERROR, (String) null,
                                ex);
                    }

            }
        }
        Gdx.app.debug(TAG, "created " + lineSet.size() + " lines");

        return lineSet;
    }

    public void colide() {

        Set<Line> lines = new HashSet<>(lineSet);
        Set<Thread> threads = new HashSet<>();
        Gdx.app.debug(TAG, "colliding " + lines.size() + " lines");

        lines.removeIf(line -> {
            for (Line line2 : lines) {
                Thread thread = new Thread(() -> {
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
                        Gdx.app.debug(TAG, "line1 collisions: " + line.collisions.size() + " line2 collisions: "
                                + line2.collisions.size() + " collision lines: " + collision.lines.size());

                    } // else
                      // Gdx.app.debug(TAG, "segments did not intersect: line1: " + line.start + " to
                      // " + line.end
                      // + " line2: " + line2.start + " to " + line2.end);
                });
                thread.start();
                threads.add(thread);
            }
            do {
                threads.removeIf(thread -> {
                    return !thread.isAlive();
                });
            } while (!threads.isEmpty());

            return true;
        });

        do {
            threads.removeIf(thread -> {
                return !thread.isAlive();
            });
        } while (!threads.isEmpty());
        Gdx.app.debug(TAG, "Collision calculations finished, found: " + collisionSet.size() + " collisions");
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
        Vector2 center = new Vector2(circle.x, circle.y);
        if (!circle.contains(origin))
            return false;

        float len = direction.dot(circle.x - origin.x, circle.y - origin.y);
        float dst2 = center.dst2(origin.x + direction.x * len, origin.y + direction.y * len);
        float r2 = circle.radius * circle.radius;

        if (intersection != null) {
            intersection.set(direction).scl(len - (float) Math.sqrt(r2 - dst2)).add(origin);
        }

        return true;
    }

    public Collection<Tile> createTileSet() throws Exception {
        Long t1 = System.currentTimeMillis();

        Collision firstCollision = collisionSet.ceiling(new Collision(Vector2.Zero));
        if (firstCollision == null)
            firstCollision = collisionSet.floor(new Collision(Vector2.Zero));

        Gdx.app.debug(TAG, "creating tile for first collision: " + firstCollision.position);
        createTile(firstCollision, 100, Vector2.Zero, Vector2.Zero, null, null, Vector2.Zero, Vector2.Zero,0);
        Gdx.app.debug(TAG, "tile set created in: " + (System.currentTimeMillis() - t1) + "ms");

        return tiles;
    }


    private void createTile(Collision collision, float sideLength, Vector2 point1, Vector2 point2, Tile lastTile, Collision lastCollision, Vector2 point3, Vector2 point4, int retries)
            throws Exception {
        
        Gdx.app.debug(TAG, "\n  creating tile for collision: " + collision.position + " with angles: "
                + collision.getAngles().length + " point1: " + point1 + " point2: " + point2);
        if (collision.getAngles().length < 4) // this should throw error not return
            return;
        if(retries > 3){
            Gdx.app.debug(TAG, "too many failed attempts, skipping tile");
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

            if(rotations > angles.length){throw new Exception("too many attempts to create tile for collision: " + collision.position);}

            attempt++;
            if (attempt > 4) {
                var angleList = Arrays.asList(angles);
                Collections.rotate(angleList, 1);
                angles = angleList.toArray(new Float[angles.length]);
                Gdx.app.debug(TAG, "too many attempts to create tile for collision, rotating and trying again");
                attempt = 0;
                rotations++;
                //throw new Exception("too many attempts to create tile for collision: " + collision.position);
            }

            for (int i = 0; i < angles.length; i++) {
                verts[i] = currentPoint;

                if (point1.epsilonEquals(currentPoint, .0001f))
                    hasPoint1 = true;
                if (point2.epsilonEquals(currentPoint, .0001f))
                    hasPoint2 = true;

                Vector2 angleVector;
                if (!revWinding) {
                    angleVector = new Vector2(MathUtils.cosDeg(angles[i]), MathUtils.sinDeg(angles[i]));
                } else {
                    angleVector = new Vector2(MathUtils.cosDeg(angles[angles.length - 1 - i]),
                            MathUtils.sinDeg(angles[angles.length - 1 - i]));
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
                        //revWinding = !revWinding;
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

        Tile tile = new Tile(Helper.vectorArrayToFloatArray(verts), Color.CYAN, collision.hashCode());

        if(lastCollision != null && lastTile != null){ //test if tile placed on wrong side
            float tileAngles = Helper.getAngle(tile.getCentroid(new Vector2()), lastTile.getCentroid(new Vector2()));
            float collisionAngles = Helper.getAngle(collision.position, lastCollision.position);
            
            if(Math.abs(tileAngles - collisionAngles) > 90){ 
                Gdx.app.debug(TAG, "Tile placed on wrong, side retrying tile creation, angle between tiles: " + tileAngles + " angle between collisions: " + collisionAngles);
                createTile(collision, sideLength, point3, point4, lastTile, lastCollision, point1, point2,retries + 1);
                return;
            }
        }
        
        tiles.add(tile);
        finishedCollisions.add(collision);
        // NavigableSet<Vector2> vertSet = tile.getVertTree();
        // Gdx.app.debug(TAG, "vertSet size: " + vertSet.size() + " verts: " + vertSet + " angles: "
        //         + getAngleOfVerts(vertSet.toArray(new Vector2[vertSet.size()]), tile.getCentroid(new Vector2())));

        for (Line line : collision.lines) {
            Collision next = line.collisions.higher(collision);
            Collision prev = line.collisions.lower(collision);

            Vector2 nextPoint1 = null, nextPoint2 = null, prevPoint1 = null, prevPoint2 = null;
            var lineAngle = normalizeAngle(line.getAngle() + 90);
            var revLineAngle = normalizeAngle(line.getAngle() - 90);
            var center = tile.getCenter();

            for (int i = 0; i < verts.length; i++) {
                int j = (i + 1) == verts.length ? 0 : i + 1;
                //float angle = normalizeAngle((float) Math.toDegrees(Math.atan2(verts[i].y - verts[j].y, verts[i].y - verts[j].y)) + 45);
                float angle;
                if (!revWinding) {
                    angle = angles[i];
                } else {
                    angle = angles[angles.length - 1 - i];
                    lineAngle = normalizeAngle(lineAngle + 180);
                    revLineAngle = normalizeAngle(revLineAngle + 180);
                }

                //Math.abs(angle - revLineAngle) < 1
                if (angle == lineAngle) {
                    nextPoint1 = verts[i];
                    nextPoint2 = verts[j];
                    //if (nextPoint1 != null) Gdx.app.debug(TAG, "found next points for line angle: " + line.getAngle() + " point1: " + nextPoint1 + " point2: " + nextPoint2 + " lineAngle: " + lineAngle + " angle: " + angle);
                } else if (angle == revLineAngle) {
                    prevPoint1 = verts[i];
                    prevPoint2 = verts[j];
                    //if (prevPoint1 != null) Gdx.app.debug(TAG, "found prev points for line angle: " + line.getAngle() + " point1: " + prevPoint1 + " point2: " + prevPoint2);
                }
            }

            if (next != null && !finishedCollisions.contains(next)) {
                Gdx.app.debug(TAG, "(next collision) creating tile for line angle: " + line.getAngle());

                if (line.getAngle() <= 90 || revWinding) {
                    createTile(next, sideLength, nextPoint1, nextPoint2, tile, collision, prevPoint1, prevPoint2,0);
                }
                else {
                    Gdx.app.debug(TAG, "inverted");
                    createTile(next, sideLength, prevPoint1, prevPoint2, tile, collision, nextPoint1, nextPoint2,0);
                }
            }

            if (prev != null && !finishedCollisions.contains(prev)) {
                Gdx.app.debug(TAG, "(prev collision) creating tile for line angle: " + line.getAngle());

                if (line.getAngle() <= 90 || revWinding) {
                    createTile(prev, sideLength, prevPoint1, prevPoint2, tile, collision, nextPoint1, nextPoint2,0);
                }
                else {
                    Gdx.app.debug(TAG, "inverted");
                    createTile(prev, sideLength, nextPoint1, nextPoint2, tile, collision, prevPoint1, prevPoint2,0);
                }
            }

            // Boolean[] corrections = { false, false, false, false };

            // Vector2 nextPoint1 =
            // vertSet.lower(line.direction.cpy().add(tile.getCentroid(new Vector2()))); //
            // cw
            // if (nextPoint1 == null) {
            // nextPoint1 = vertSet.getLast();
            // corrections[0] = true;
            // }

            // Vector2 nextPoint2 =
            // vertSet.higher(line.direction.cpy().add(tile.getCentroid(new Vector2()))); //
            // ccw
            // if (nextPoint2 == null) {
            // nextPoint2 = vertSet.getFirst();
            // corrections[1] = true;
            // }

            // Vector2 prevPoint1 =
            // vertSet.higher(line.direction.cpy().add(tile.getCentroid(new
            // Vector2())).scl(-1));
            // if (prevPoint1 == null) {
            // prevPoint1 = vertSet.getFirst();
            // corrections[2] = true;
            // }

            // Vector2 prevPoint2 =
            // vertSet.lower(line.direction.cpy().add(tile.getCentroid(new
            // Vector2())).scl(-1));
            // if (prevPoint2 == null) {
            // prevPoint2 = vertSet.getLast();
            // corrections[3] = true;
            // }

            // if (next != null && !finishedCollisions.contains(next)) {
            //     Gdx.app.debug(TAG,
            //             "(next collision) creating tile for line angle: " + line.getAngle()
            //                     + " angle from this point to next point: " +
            //                     next.position.angleDeg(collision.position)
            //                     + nextPoint2 + " corrections: " + TileHelper.arrayContents(corrections));
            

            // if (line.getAngle() <= 90) {
            // if (nextPoint1 == nextPoint2)
            // throw new Exception("point1 and point2 are equal: point1: " + nextPoint1 + "
            // point2: "
            // + nextPoint2 + " corrections: " + TileHelper.arrayContents(corrections));
            // createTile(next, sideLength, nextPoint1, nextPoint2, tile);
            // } else {
            // if (prevPoint1 == prevPoint2)
            // throw new Exception("point1 and point2 are equal: point1: " + prevPoint1 + "
            // point2: "
            // + prevPoint2 + " corrections: " + TileHelper.arrayContents(corrections));
            // createTile(next, sideLength, prevPoint1, prevPoint2, tile);
            // }
            // }

            // if (prev != null && !finishedCollisions.contains(prev)) {
            // Gdx.app.debug(TAG,
            // "(prev collision) creating tile for line angle: " + line.getAngle()
            // + " angle from this point to next point: " +
            // prev.position.angleDeg(collision.position)
            // + nextPoint2 + " corrections: " + TileHelper.arrayContents(corrections));

            // if (line.getAngle() <= 90) {
            // if (prevPoint1 == prevPoint2)
            // throw new Exception("point1 and point2 are equal: point1: " + prevPoint1 + "
            // point2: "
            // + prevPoint2 + " corrections: " + TileHelper.arrayContents(corrections));
            // createTile(prev, sideLength, prevPoint1, prevPoint2, tile);
            // } else {
            // if (nextPoint1 == nextPoint2)
            // throw new Exception("point1 and point2 are equal: point1: " + nextPoint1 + "
            // point2: "
            // + nextPoint2 + " corrections: " + TileHelper.arrayContents(corrections));
            // createTile(prev, sideLength, nextPoint1, nextPoint2, tile);
            // }
            // }
        }
        // });
        // thread.start();

        // while (thread.isAlive()) {}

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

    public NavigableSet<RayReference> getRayReferenceSet() {
        return rayReferenceSet;
    }

    public Set<Line> getLineSet() {
        return lineSet;
    }

}
