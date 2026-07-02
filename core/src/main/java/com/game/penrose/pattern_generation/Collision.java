package com.game.penrose.pattern_generation;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

import com.badlogic.gdx.math.Vector2;
import com.game.penrose.helpers.Helper;

public class Collision implements Comparable<Collision> {
    // public String id;
    private final float EPSILON; // = .0001f;
    public Vector2 position;
    private static final String TAG = Collision.class.getSimpleName();
    public Set<Line> lines = new HashSet<>();

    public Collision(Vector2 position) {
        // this.id = id;
        //float x = (float) Math.round(position.x * 1000) / 1000f;

        this.position = new Vector2((float) Math.round(position.x * 1000) / 1000f,(float) Math.round(position.y * 1000) / 1000f);
        EPSILON = Math.ulp(position.x > position.y ? position.x : position.y) * 10;
        //EPSILON = .0001f;
        //this.position = position.cpy();
        // this.rays.add(currentRay);
    }

    public Float[] getAngles(){
        TreeSet<Float> angleSet = new TreeSet<>();

        lines.forEach(line -> {
            float angle = line.getAngle();
            float angle2 = angle - 90;
            angle = angle + 90;
            if(angle2 < 0) angle2 = 360 + angle2;

            angleSet.add(angle);
            angleSet.add(angle2);
            // Gdx.app.debug(TAG, "collision at: " + position + " with line angle: " + angle + " and " + angle2);
        });
        return angleSet.toArray(Float[]::new);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj.getClass() != this.getClass())
            return false;

        return position.epsilonEquals(((Collision) obj).position, EPSILON);
    }

    @Override
    public int hashCode() {
        return Helper.roundVector(position.cpy(), EPSILON).hashCode();
    }

    @Override
    public int compareTo(Collision o) {

        if (this.position.x > o.position.x)
            return 1;
        if (this.position.x < o.position.x)
            return -1;
        if (this.position.x == o.position.x) {
            if (this.position.y > o.position.y)
                return 1;
            if (this.position.y < o.position.y)
                return -1;
            return 0;
        }
        return 0;
    }

    // public Color getColor(){
    //     Color color = null;
    //     for (Line line : lines) {
    //         if (color == null) color = line.color;
    //         else ColorTools.toColor(color,FloatColors.lerpFloatColors(ColorTools.fromColor(color), ColorTools.fromColor(line.color), .5f));
    //         //FloatColors.mix(ColorTools.fromColor(color),ColorTools.fromColor(line.color)
    //     }
    //     return color;
    // }
    

}
