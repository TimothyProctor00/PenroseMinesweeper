package com.game.penrose.pattern_generation;

import java.util.LinkedHashSet;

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

    private static void getCollisionsForRay(Ray currentRay, LinkedHashSet<Ray> currentRaySet, LinkedHashSet<LinkedHashSet<Ray>> raySets){

        for (LinkedHashSet<Ray> raySet : raySets) {
            if(raySet == currentRaySet) continue;

            for (Ray ray : raySet) {
                
                Thread thread = new Thread(() -> {
                    Vector2 origin1 = new Vector2(currentRay.origin.x, currentRay.origin.y);
                    Vector2 direction1 = new Vector2(currentRay.direction.x, currentRay.direction.y);
                    Vector2 origin2 = new Vector2(ray.origin.x, ray.origin.y);
                    Vector2 direction2 = new Vector2(ray.direction.x, ray.direction.y);

                    float scalor = Intersector.intersectRayRay(origin1, direction1, origin2, direction2);
                    Vector3 intersectionPoint =  new Vector3();
                    currentRay.getEndPoint(intersectionPoint, scalor);

                    
                });
            }
        }
    }
    
}
