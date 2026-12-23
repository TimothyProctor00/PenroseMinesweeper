package com.game.penrose.views;

import com.game.penrose.Main;

import space.earlygrey.shapedrawer.ShapeDrawer;
import space.earlygrey.shapedrawer.scene2d.ShapeDrawerDrawable;

public class DrawableTile extends ShapeDrawerDrawable{

    // private Color color;
    private int colorId;
    // private Color borderColor;

    public DrawableTile(int colorId) {
        // this.borderColor = Main.getBaseColorComp();
        this.colorId = colorId;
    }

    //public DrawableTile()

    @Override
    public void drawShapes(ShapeDrawer shapeDrawer, float x, float y, float width, float height) {
        shapeDrawer.filledRectangle(x, y, width, height, Main.getPalette().getColor(colorId));
        shapeDrawer.rectangle(x, y, width, height, Main.getBaseColorComp(), 5);
    }
    
}
