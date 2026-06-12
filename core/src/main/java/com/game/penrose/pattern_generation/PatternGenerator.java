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
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileHelper;

public class PatternGenerator {
    private String TAG = PatternGenerator.class.getSimpleName();
    private Set<Line> lineSet = Collections.synchronizedSet(new HashSet<>());
    private LinkedHashSet<Tile> tiles = new LinkedHashSet<>();
    ArrayList<Thread> Tilethreads = new ArrayList<>();

    private NavigableSet<Collision> collisionSet = Collections
            .synchronizedNavigableSet(new TreeSet<>((Collision o1, Collision o2) -> {
                if (o1.position == null)
                    return -1;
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

                lineSet.add(new Line(new Vector2(lineStartPoint.x, lineStartPoint.y),
                        new Vector2(lineEndPoint.x, lineEndPoint.y)));
                Gdx.app.debug(TAG, "added line: start: " + lineStartPoint + " end: " + lineEndPoint);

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
                    }
                });
                thread.start();
            }

            do {
                threads.removeIf(thread -> {
                    return !thread.isAlive();
                });
            } while (!threads.isEmpty());

            return true;
        });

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
        createTile(firstCollision, 100, Vector2.Zero, Vector2.Zero);
        // finishedCollisions.add(firstCollision);
        return tiles;
    }

    private NavigableSet<Collision> finishedCollisions = Collections.synchronizedNavigableSet(new TreeSet<>());

    private void createTile(Collision collision, float sideLength, Vector2 point1, Vector2 point2) {
        finishedCollisions.add(collision);
        Gdx.app.debug(TAG, "creating tile for collision: " + collision.position + " with angles: "
                + collision.getAngles().length + " point1: " + point1 + " point2: " + point2);
        if (collision.getAngles().length < 4) return;

        // Thread thread = new Thread( () -> {

        Float[] angles = collision.getAngles();
        Vector2 currentPoint = point2;
        Vector2[] verts = new Vector2[angles.length];

        for (int i = 0; i < angles.length; i++) {
            verts[i] = currentPoint;

            Vector2 angleVector = new Vector2(MathUtils.cosDeg(angles[i]), MathUtils.sinDeg(angles[i]));
            currentPoint = angleVector.scl(sideLength).add(currentPoint);
        }

        Tile tile = new Tile(TileHelper.vectorArrayToFloatArray(verts), Color.CYAN, collision.hashCode());
        tiles.add(tile);
        NavigableSet<Vector2> vertSet = tile.getVertTree();
        Gdx.app.debug(TAG, "vertSet size: " + vertSet.size());

        for (Line line : collision.lines) {
            Collision next = line.collisions.higher(collision);
            Collision prev = line.collisions.lower(collision);

            if (next != null && !finishedCollisions.contains(next)) {
                Vector2 nextPoint1 = vertSet.lower(line.end);
                if (nextPoint1 == null) {
                    nextPoint1 = vertSet.getLast();
                }

                Vector2 nextPoint2 = vertSet.higher(line.end);
                if (nextPoint2 == null) {
                    nextPoint2 = vertSet.getFirst();
                }

                createTile(next, sideLength, nextPoint1, nextPoint2);
            }

            if (prev != null && !finishedCollisions.contains(prev)) {
                Vector2 prevPoint1 = vertSet.lower(line.start);
                if (prevPoint1 == null) {
                    prevPoint1 = vertSet.getLast();
                }

                Vector2 prevPoint2 = vertSet.higher(line.start);
                if (prevPoint2 == null) {
                    prevPoint2 = vertSet.getFirst();
                }

                createTile(prev, sideLength, prevPoint1, prevPoint2);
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
