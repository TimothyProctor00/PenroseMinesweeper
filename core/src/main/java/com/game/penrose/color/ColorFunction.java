package com.game.penrose.color;

import com.badlogic.gdx.graphics.Color;
@FunctionalInterface
public interface ColorFunction {
    public abstract Color[] defineColors(int size, Color baseColor);
}
