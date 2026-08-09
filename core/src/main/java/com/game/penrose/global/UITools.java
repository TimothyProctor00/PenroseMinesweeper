package com.game.penrose.global;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.game.penrose.Main;

public abstract class UITools {
    //public static final Skin SKIN = new Skin(new FileHandle("assets\\ui\\uiskin.json"));
    public static final Skin SKIN = new Skin(new FileHandle("assets\\ui\\tracer\\skin\\tracer-ui.json"));
    private static final FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
            Gdx.files.internal("assets\\ui\\RaelaGrotesqueRegular-e9476.ttf"));

    // public static TextButton defaultTextButton(String text, ChangeListener
    // eventListener) {
    // var button = new TextButton(text, SKIN);
    // button.addListener(eventListener);

    // var style = button.getStyle();
    // style.font = getFont(32);
    // button.setStyle(style);

    // return button;
    // }

    // public static Cell<TextButton> configTextButton(Cell<TextButton> cell) { //
    // TODO put button in container instead.
    // cell.expand().center().width(300).height(75);
    // return cell;
    // }

    // public static Cell<TextButton> defaultTextButton(Table table, String text,
    // ChangeListener eventListener) {
    // return configTextButton(table.add(defaultTextButton(text, eventListener)));
    // }

    public static Container<TextButton> defaultTextButton(String text, ChangeListener eventListener) {
        //SKIN.get("color", Color.class).set(Main.getBaseColorComp());
        var button = new TextButton(text, SKIN);
        button.addListener(eventListener);

        var style = button.getStyle();
        style.font = getFont(32);
        style.fontColor = Main.getBaseColorComp();
        button.setStyle(style);
        button.setColor(Main.getBaseColorComp());
        

        var container = new Container<>(button);
        return container.center().width(600).height(75);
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
}
