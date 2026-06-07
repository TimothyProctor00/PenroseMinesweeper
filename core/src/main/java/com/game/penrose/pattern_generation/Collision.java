package com.game.penrose.pattern_generation;

import java.util.ArrayList;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.collision.Ray;

public class Collision implements Comparable<Collision>{
    public String id;
    public Vector2 position;
    public ArrayList<Ray> rays;

    public Collision(String id, Vector2 position, ArrayList<Ray> rays) {
        this.id = id;
        this.position = position;
        this.rays = rays;
    }

    @Override
    public int compareTo(Collision o) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'compareTo'");
    }
    
    
}
