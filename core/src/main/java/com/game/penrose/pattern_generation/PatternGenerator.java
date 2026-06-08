package com.game.penrose.pattern_generation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map.Entry;
import java.util.TreeSet;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;

public abstract class PatternGenerator {

    public static LinkedHashSet<Ray> createLineRow(float angle, float offset, float shift, float disorder, int amount) {
        Vector2 lineSetOrigin = new Vector2(0, shift - (.5f * amount * offset));
        LinkedHashSet<Ray> lineSet = new LinkedHashSet<>();

        for (int i = 0; i < amount; i++) {

            Vector2 lineOrigin = new Vector2(0, i * offset).rotateAroundDeg(lineSetOrigin, angle);
            Ray ray = new Ray(
                    new Vector3(lineOrigin, 0),
                    new Vector3(new Vector2(1, 0).rotateAroundDeg(new Vector2(0, 0), angle), 0));
            lineSet.add(ray);

            // if (i != 0) {
            // lineOrigin = new Vector2(0,-1 * i * offset).rotateAroundDeg(lineSetOrigin,
            // angle);
            // ray = new Ray(
            // new Vector3(lineOrigin, 0),
            // new Vector3(new Vector2(1, 0).rotateAroundDeg(new Vector2(0, 0), angle), 0)
            // );
            // lineSet.add(ray);
            // }
        }

        return lineSet;
    }

    public static void colideRays(LinkedHashSet<LinkedHashSet<Ray>> raySets) {

        Collection<Collision> CollisionSet = Collections.synchronizedSortedSet(new TreeSet<>((Collision o1, Collision o2) -> {
            if(o1.position.x > o2.position.x) return 1;
            if(o1.position.x < o2.position.x) return -1;
            if(o1.position.x == o2.position.x) {
                if(o1.position.y > o2.position.y) return 1;
                if(o1.position.y < o2.position.y) return -1;
                return 0;
            }
            return 0;
        }));

        // Entry<Integer, LinkedHashSet<Ray>> entry = raySets.pollFirstEntry();
        raySets.removeIf(raySet -> {
            for (Ray ray : raySet) {
                
                

            }
            return true;
        });

        // entry.getValue().forEach(ray -> {
        // //Intersector.intersectRayRay(ray.origin, direction1, start2, direction2)
        // for (iterable_type iterable_element : iterable) {

        // }
        // });

    }

    private static void getCollisionsForRay(Ray currentRay, LinkedHashSet<Ray> currentRaySet, LinkedHashSet<LinkedHashSet<Ray>> raySets, Collection<Collision> CollisionSet){

        CollisionRay currentRayCollisions = new CollisionRay(currentRay);
        

        for (LinkedHashSet<Ray> raySet : raySets) {
            if(raySet == currentRaySet) continue;

            for (Ray ray : raySet) {
                Thread thread = new Thread(() -> {
                    
                    // CollisionRay rayCollisions = new CollisionRay(ray);
                    Vector2 origin1 = new Vector2(currentRay.origin.x, currentRay.origin.y);
                    Vector2 direction1 = new Vector2(currentRay.direction.x, currentRay.direction.y);
                    Vector2 origin2 = new Vector2(ray.origin.x, ray.origin.y);
                    Vector2 direction2 = new Vector2(ray.direction.x, ray.direction.y);

                    float scalor = Intersector.intersectRayRay(origin1, direction1, origin2, direction2);
                    Vector3 intersectionPoint = new Vector3();
                    currentRay.getEndPoint(intersectionPoint, scalor);
                    Vector2 intersection = new Vector2(intersectionPoint.x,intersectionPoint.y);

                    Collision collision = new Collision(intersection, currentRayCollisions);
                    if (!CollisionSet.contains(collision)) {
                        CollisionSet.add(collision);
                        currentRayCollisions.s.add(new Entry<Float,Collision>());
                    }
                });
            }
        }
    }
    
}
