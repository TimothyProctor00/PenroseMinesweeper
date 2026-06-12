package com.game.penrose.pattern_generation;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.math.collision.Segment;

public class RayReference {
    public Ray ray;
    public SortedMap<Float,Collision> s;

    public RayReference(Ray ray) {
        this.ray = ray;
        s= Collections.synchronizedSortedMap(new TreeMap<>());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj.getClass() == this.getClass()) {
            return ray.equals(((RayReference) obj).ray);
        }
        return ray.equals(obj);
    }

    public Segment getSegment(){
        

        return null;
    }

    

}
