package com.game.penrose.pattern_generation;

import java.util.Collections;
import java.util.Map.Entry;
import java.util.SortedSet;
import java.util.TreeSet;

import com.badlogic.gdx.math.collision.Ray;

public class CollisionRay {
    public Ray ray;
    public SortedSet<Entry<Float,Collision>> s;

    public CollisionRay(Ray ray) {
        this.ray = ray;

        s = Collections.synchronizedSortedSet(new TreeSet<>((Entry<Float,Collision> o1, Entry<Float,Collision> o2) -> {
            if (o1.getKey() > o2.getKey()) return 1;
            if (o1.getKey() < o2.getKey()) return -1;

            return 0;
        }));

        
    }

}
