package com.game.penrose.global;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.penrose.Main;
import com.game.penrose.views.DrawableTile;

import space.earlygrey.shapedrawer.ShapeDrawer;

public abstract class UITools {
    //public static final Skin SKIN = new Skin(new FileHandle("assets\\ui\\uiskin.json"));
    public static final Skin SKIN = new Skin(new FileHandle("assets\\ui\\tracer\\skin\\tracer-ui.json"));
    public static final Viewport UI_VIEWPORT = new ExtendViewport(1179 / 2 + 20, 2556 / 2 + 20);
    public static final Batch UI_Batch = new PolygonSpriteBatch();
    private static final String TAG = UITools.class.getSimpleName();

    private static final FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
            Gdx.files.internal("assets\\ui\\RaelaGrotesqueRegular-e9476.ttf"));
    private static final ShapeDrawer sd = Helper.getShapeDrawer(UI_Batch);

    public static Container<TextButton> defaultTextButton(String text, int colorId, ChangeListener eventListener) {
        //SKIN.get("color", Color.class).set(Main.getBaseColorComp());
        var button = new TextButton(text, SKIN);
        button.addListener(eventListener);

        var style = button.getStyle();
        style.font = getFontContrast(32, Main.getPalette().getColor(colorId));
        //style.fontColor = Main.getBaseColorComp();
        button.setStyle(style);
        button.setColor(Main.getBaseColorComp());

        //button.set
        
        var container = new Container<>(button);
        var bg = new DrawableTile(colorId);
        bg.setShapeDrawer(sd);
        container.setBackground(bg);
        //container.pad(0, 10, 0, 10);
        return container.center().width(600).height(75);
    }

    public static BitmapFont getFontContrast(int size, Color backgroundColor) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        if (Helper.isBright(backgroundColor)) {
            Gdx.app.debug(TAG, "coloring font black");
            parameter.color = Color.BLACK;
        } else {
            Gdx.app.debug(TAG, "coloring font white");
            parameter.color = Color.WHITE;
        }

        BitmapFont font = generator.generateFont(parameter);
        
        
        //generator.dispose();

        return font;
    }

    public static BitmapFont getFont(int size) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        
        BitmapFont font = generator.generateFont(parameter);
        
        //generator.dispose();

        return font;
    }
    
    public static <T extends Actor> Container<T> putInContainer(T widget, float width, float height) {
        Container<T> container = new Container<>(widget);
        return container.center().width(width).height(height);
    }

    public static <T extends Actor> Container<T> putInVisableContainer(T widget, float width, float height, int colorId) {
        Container<T> container = new Container<>(widget);
        var bg = new DrawableTile(colorId);
        bg.setShapeDrawer(sd);
        container.setBackground(bg);
        return container.center().width(width).height(height);
    }

    public static Container<Label> defaultLabel(String text, int alignment, int fontSize, int backgroundColor) {
        var label = new Label(text, SKIN);
        var style = label.getStyle();

        style.font = getFontContrast(fontSize, Main.getPalette().getColor(backgroundColor));

        label.setStyle(style);
        label.setAlignment(alignment);

        // label.setSize(600, 75);

        var container = new Container<>(label);
        // var bg = new DrawableTile(Main.getPalette().getColor(1));
        // bg.setShapeDrawer(sd);
        // container.setBackground(bg);
        //container.pad(0, 10, 0, 10);
        return container.center().width(600).height(75);

        // return label;
    }
}
