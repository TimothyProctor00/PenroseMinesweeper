package com.game.penrose.pattern_generation;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;

public class Line implements Comparable<Line> {
    public final Vector2 start, end, direction;
    public final NavigableSet<Collision> collisions;

    public Line(Vector2 start, Vector2 end) {

        var dir = end.cpy().sub(start);
        if (dir.angleDeg() >= 180) {
            dir.rotateDeg(180);
            this.end = start;
            this.start = end;
            Gdx.app.debug("Line", "Reversing line direction");
        } else {
            this.end = end;
            this.start = start;
        }

        this.direction = dir;

        collisions = Collections.synchronizedNavigableSet(new TreeSet<>());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj.getClass() != this.getClass())
            return false;

        return ((Line) obj).start == start && ((Line) obj).end == end;
    }

    @Override
    public int compareTo(Line o) {
        if (start.hashCode() > o.start.hashCode())
            return 1;
        if (start.hashCode() < o.start.hashCode())
            return -1;
        if (start.hashCode() == o.start.hashCode()) {
            if (end.hashCode() > o.end.hashCode())
                return 1;
            if (end.hashCode() < o.end.hashCode())
                return -1;
            return 0;
        }
        return 0;
    }

    public float getAngle() {
        float angle = (float) Math.toDegrees(Math.atan2(end.y - start.y, end.x - start.x));
        //float angle =  direction.angleDeg();
        //angle = (float) Math.floor(angle * 10f) /10f;

        return angle;
    }

}
