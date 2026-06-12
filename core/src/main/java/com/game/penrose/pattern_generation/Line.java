package com.game.penrose.pattern_generation;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.TreeSet;

import com.badlogic.gdx.math.Vector2;

public class Line implements Comparable<Line> {
    public Vector2 start, end;
    public NavigableSet<Collision> collisions;

    public Line(Vector2 start, Vector2 end) {
        this.end = end;
        this.start = start;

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

    public float getAngle(){
        return end.angleDeg(start);
    }

}
