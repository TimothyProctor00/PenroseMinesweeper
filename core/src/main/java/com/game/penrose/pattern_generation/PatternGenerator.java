package com.game.penrose.pattern_generation;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.NavigableSet;
import java.util.TreeSet;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;

public class PatternGenerator {
    private NavigableSet<Collision> CollisionSet = Collections
            .synchronizedNavigableSet(new TreeSet<>((Collision o1, Collision o2) -> {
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

    public static LinkedHashSet<Ray> createLineRow(float angle, float offset, float shift, float disorder, int amount) {
        Vector2 lineSetOrigin = new Vector2(0, shift - (.5f * amount * offset));
        LinkedHashSet<Ray> lineSet = new LinkedHashSet<>();

        for (int i = 0; i < amount; i++) {
            Vector2 lineOrigin = new Vector2(0, i * offset).rotateAroundDeg(lineSetOrigin, angle);
            Ray ray = new Ray(
                    new Vector3(lineOrigin, 0),
                    new Vector3(new Vector2(1, 0).rotateAroundDeg(new Vector2(0, 0), angle), 0));
            lineSet.add(ray);
        }

        return lineSet;
    }

    public void colideRays(LinkedHashSet<LinkedHashSet<Ray>> raySets) {
        raySets.removeIf(raySet -> {
            for (Ray ray : raySet) {
                getCollisionsForRay(ray, raySet, raySets);
            }
            return true;
        });
    }

    private void getCollisionsForRay(Ray currentRay, LinkedHashSet<Ray> currentRaySet,
            LinkedHashSet<LinkedHashSet<Ray>> raySets) {

        for (LinkedHashSet<Ray> raySet : raySets) {
            if (raySet == currentRaySet)
                continue;

            for (Ray ray : raySet) {
                Thread thread = new Thread(() -> {

                    Vector2 origin1 = new Vector2(currentRay.origin.x, currentRay.origin.y);
                    Vector2 direction1 = new Vector2(currentRay.direction.x, currentRay.direction.y);
                    Vector2 origin2 = new Vector2(ray.origin.x, ray.origin.y);
                    Vector2 direction2 = new Vector2(ray.direction.x, ray.direction.y);

                    float scalor = Intersector.intersectRayRay(origin1, direction1, origin2, direction2);
                    Vector3 intersectionPoint = new Vector3();
                    currentRay.getEndPoint(intersectionPoint, scalor);
                    Vector2 intersection = new Vector2(intersectionPoint.x, intersectionPoint.y);

                    Collision collision;
                    RayReference thisRayReferance;
                    RayReference otherRayReference;

                    do { 
                        collision = findOrCreateNew(CollisionSet, new Collision(intersection));
                        otherRayReference = findOrCreateNew(rayReferenceSet, new RayReference(ray));
                        thisRayReferance = findOrCreateNew(rayReferenceSet, new RayReference(currentRay));
                    } while (!rayReferenceSet.contains(otherRayReference)); //prevents potential concurrency problem, i think

                    collision.rays.addAll(Arrays.asList(new RayReference[] {thisRayReferance,otherRayReference}));
                    thisRayReferance.s.put(scalor, collision);
                    otherRayReference.s.put(scalor, collision);

                });

            }
        }
    }

    private static <T> T findOrCreateNew(NavigableSet<T> set, T a) {
        var testItem = set.floor(a);
        if (a.equals(testItem)) {
            return testItem;
        }
        set.add(a);
        return a;
    }

}

