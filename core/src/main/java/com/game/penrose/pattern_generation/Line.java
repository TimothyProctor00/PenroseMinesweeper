package com.game.penrose.pattern_generation;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.game.penrose.helpers.Helper;

public class Line implements Comparable<Line> {
    public final Vector2 start, end, direction;
    // public final Color color;
    public final NavigableSet<Collision> collisions;
    private final float angle;

    public Line(Vector2 start, Vector2 end, float angle) {

        var dir = end.cpy().sub(start);
        if (dir.angleDeg() >= 180) {
            dir.rotateDeg(180);
            this.end = start;
            this.start = end;
            this.angle = Helper.normalizeAngle(angle + 180);
            Gdx.app.debug("Line", "Reversing line direction");
        } else {
            this.end = end;
            this.start = start;
            this.angle = angle;
        }

        this.direction = dir;
        //this.color = color;

        collisions = Collections.synchronizedNavigableSet(new TreeSet<>((Collision o1, Collision o2) -> {
            Float dst1 = this.start.dst2(o1.position);
            Float dst2 = this.start.dst2(o2.position);
            return dst1.compareTo(dst2);
        }));
    }

    @Override
    public boolean equals(Object obj) {
        if (obj.getClass() != this.getClass())
            return false;

        return ((Line) obj).start.epsilonEquals(start) && ((Line) obj).end.epsilonEquals(end);
    }

    @Override public int hashCode() {
        final int prime = 71;
		int result = 1;
		result = prime * result + this.start.hashCode();
		result = prime * result + this.end.hashCode();
		return result;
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
        //float angle = (float) Math.toDegrees(Math.atan2(end.y - start.y, end.x - start.x));
        return this.angle;
    }

    

}
