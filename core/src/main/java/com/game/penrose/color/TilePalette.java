package com.game.penrose.color;

import com.badlogic.gdx.graphics.Color;

public interface TilePalette {
    public abstract Color getColor(int colorID);
    public abstract Color getBaseColor();
}
