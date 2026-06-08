package com.game.penrose.pattern_generation;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.math.Vector2;

public class Collision {
    //public String id;
    public Vector2 position;
    public Set<CollisionRay> rays = new HashSet<>();

    public Collision(Vector2 position, CollisionRay currentRay) {
        //this.id = id;
        this.position = position;
        this.rays.add(currentRay);
    }


    @Override
    public boolean equals(Object obj) {
        return position.idt(((Collision) obj).position);
    }

    
    
    
}
