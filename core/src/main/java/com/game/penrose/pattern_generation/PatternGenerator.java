package com.game.penrose.pattern_generation;

import java.util.ArrayList;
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
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileHelper;

public class PatternGenerator {
    private String TAG = PatternGenerator.class.getSimpleName();
    private Set<Line> lineSet = Collections.synchronizedSet(new HashSet<>());
    private LinkedHashSet<Tile> tiles = new LinkedHashSet<>();
    ArrayList<Thread> Tilethreads = new ArrayList<>();

    private NavigableSet<Collision> collisionSet = Collections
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
    private NavigableSet<RayReference> rayReferenceSet = Collections.synchronizedNavigableSet(new TreeSet<>());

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

    public Collection<Tile> createTileSet() {

        Collision firstCollision = collisionSet.ceiling(new Collision(Vector2.Zero));
        Gdx.app.debug(TAG, "creating tile for first collision: " + firstCollision.position);
        createTile(firstCollision, 100, Vector2.Zero, Vector2.Zero, null);
        // finishedCollisions.add(firstCollision);
        return tiles;
    }

    private NavigableSet<Collision> finishedCollisions = Collections.synchronizedNavigableSet(new TreeSet<>());

    private void createTile(Collision collision, float sideLength, Vector2 point1, Vector2 point2, Tile lastTile) {
        finishedCollisions.add(collision);
        Gdx.app.debug(TAG, "creating tile for collision: " + collision.position + " with angles: "
                + collision.getAngles().length + " point1: " + point1 + " point2: " + point2);
        if (collision.getAngles().length < 4)
            return;

        // Thread thread = new Thread( () -> {

        Float[] angles = collision.getAngles();
        Gdx.app.debug(TAG, "angles for collision: " + TileHelper.arrayContents(angles));
        Vector2 startPoint = point1;
        boolean revWinding = false;
        boolean retry = false;

        Vector2[] verts = new Vector2[angles.length];
        int attempt = 0;

        do {
            retry = false;
            boolean hasPoint1 = false;
            boolean hasPoint2 = false;
            var currentPoint = startPoint;

            int timesIntersected = 0;
            attempt++;
            if (attempt > 5) {
                Gdx.app.debug(TAG, "too many attempts to create tile for collision: " + collision.position
                        + ", skipping tile creation");
                return;
            }

            for (int i = 0; i < angles.length; i++) {

                verts[i] = currentPoint;

                if (point1.epsilonEquals(currentPoint, .0001f))
                    hasPoint1 = true;
                if (point2.epsilonEquals(currentPoint, .0001f))
                    hasPoint2 = true;

                Vector2 angleVector = null;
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
                        new FloatArray(TileHelper.vectorArrayToFloatArray(verts)));
            }

            if (lastTile != null) {
                if (!hasPoint1 || !hasPoint2) {
                    Gdx.app.debug(TAG, "failed check: " + hasPoint1 + " " + hasPoint2 + " verts: "
                            + TileHelper.arrayContents(verts));

                    if (startPoint == point1)
                        startPoint = point2;
                    else
                        startPoint = point1;

                    if (intersect) {
                        revWinding = !revWinding;
                        Gdx.app.debug(TAG,
                                "retrying tile creation with reversed winding and points swapped, timesIntersected: "
                                        + intersect);
                    } else {
                        Gdx.app.debug(TAG,
                                "retrying tile creation with points swapped, timesIntersected: " + intersect);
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

        Tile tile = new Tile(TileHelper.vectorArrayToFloatArray(verts), Color.CYAN, collision.hashCode());
        tiles.add(tile);
        NavigableSet<Vector2> vertSet = tile.getVertTree();
        // vertSet.add()
        Gdx.app.debug(TAG, "vertSet size: " + vertSet.size() + " verts: " + vertSet);

        for (Line line : collision.lines) {
            Collision next = line.collisions.higher(collision);
            Collision prev = line.collisions.lower(collision);

            Vector2 nextPoint1 = vertSet.lower(line.direction.cpy().add(tile.getCentroid(new Vector2()))); // cw
            if (nextPoint1 == null) {
                nextPoint1 = vertSet.getFirst();
                //Gdx.app.debug(TAG, "nextPoint1 was null, set to last: " + nextPoint1);
            }

            Vector2 nextPoint2 = vertSet.higher(line.direction.cpy().add(tile.getCentroid(new Vector2()))); // ccw
            if (nextPoint2 == null) {
                nextPoint2 = vertSet.getLast();
                //Gdx.app.debug(TAG, "nextPoint2 was null, set to first: " + nextPoint2);
            }

            Vector2 prevPoint1 = vertSet.higher(line.direction.cpy().add(tile.getCentroid(new Vector2())).scl(-1));
            if (prevPoint1 == null) {
                prevPoint1 = vertSet.getFirst();
                //Gdx.app.debug(TAG, "prevPoint1 was null, set to first: " + prevPoint1);
            }

            Vector2 prevPoint2 = vertSet.lower(line.direction.cpy().add(tile.getCentroid(new Vector2())).scl(-1));
            if (prevPoint2 == null) {
                prevPoint2 = vertSet.getLast();
                //Gdx.app.debug(TAG, "prevPoint2 was null, set to last: " + prevPoint2);
            }

            if (next != null && !finishedCollisions.contains(next)) {
                Gdx.app.debug(TAG, "(next collision) creating tile for line angle: " + line.getAngle());
                if (line.getAngle() < 90) {
                    createTile(next, sideLength, nextPoint1, nextPoint2, tile);
                } else createTile(next, sideLength, prevPoint1, prevPoint2, tile);
            }

            if (prev != null && !finishedCollisions.contains(prev)) {
                Gdx.app.debug(TAG, "(prev collision) creating tile for line angle: " + line.getAngle());
                if (line.getAngle() < 90) {
                    createTile(prev, sideLength, prevPoint1, prevPoint2, tile);
                } else createTile(prev, sideLength, nextPoint1, nextPoint2, tile);
            }
        }
        // });
        // thread.start();

        // while (thread.isAlive()) {}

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
