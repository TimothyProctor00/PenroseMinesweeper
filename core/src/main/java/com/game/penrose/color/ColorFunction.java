package com.game.penrose.color;

import com.badlogic.gdx.graphics.Color;

public interface ColorFunction {
    public abstract Color[] defineColors(int size, Color baseColor, float range);
}
