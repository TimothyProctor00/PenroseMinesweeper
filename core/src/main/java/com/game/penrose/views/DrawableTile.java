package com.game.penrose.views;

import com.badlogic.gdx.graphics.Color;
import com.game.penrose.Main;

import space.earlygrey.shapedrawer.ShapeDrawer;
import space.earlygrey.shapedrawer.scene2d.ShapeDrawerDrawable;

public class DrawableTile extends ShapeDrawerDrawable{

    private Color color;
    private Color borderColor;

    public DrawableTile(Color color) {
        this.borderColor = Main.getBaseColorComp();
        this.color = color;
    }

    //public DrawableTile()

    @Override
    public void drawShapes(ShapeDrawer shapeDrawer, float x, float y, float width, float height) {
        shapeDrawer.filledRectangle(x, y, width, height, color);
        shapeDrawer.rectangle(x, y, width, height, borderColor, 5);
    }
    
}
