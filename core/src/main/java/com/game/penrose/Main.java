package com.game.penrose;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.game.penrose.global.Helper;
import com.game.penrose.screens.MainMenu;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main extends Game {
    public static Color baseColor = Helper.randomColor();

    @Override
    public void create() {
        //batch = new SpriteBatch();
        this.setScreen(new MainMenu(this));
    }

    @Override
    public void setScreen(Screen screen) {
        var prev = this.screen;
        super.setScreen(screen);
        if (prev != null) prev.dispose();
    }

    public static Color getBaseColorComp() {
        return Helper.getComplement(baseColor.cpy());
    }

    

    // public static void switchScreen(Screen screen) {
    //     this.setScreen(screen);
    // }
    
}