package com.game.penrose.mesh;

import java.util.ArrayList;
import java.util.Collection;

import com.badlogic.gdx.math.Polygon;

public abstract class Tileable {
    protected Collection<Polygon> shapes = new ArrayList<>();
    public float width, height, shift;

    public Collection<Polygon> getShapes(int x, int y) {
        return shapes;
    }

    public Tileable() {
        loadShapes();
    }

    protected abstract void loadShapes();

    public static class SquareGrid  extends Tileable{

        @Override
        protected void loadShapes() {
            this.shapes.add(new Polygon(new float[] {
                0, 0,
                100, 0,
                100, 100,
                0, 100
            }));

            width = 100;
            height = 100;
            shift = 0;
        }

    }
}
