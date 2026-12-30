package com.game.penrose;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.game.penrose.color.TilePalette;
import com.game.penrose.controllers.ColorRandomizationController;
import com.game.penrose.global.Helper;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.screens.MainMenu;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main extends Game {
    private static Color baseColor = Helper.randomColor();
    private static String TAG = Main.class.getSimpleName();
    private static TilePalette palette = (new ColorRandomizationController(Main.baseColor)).getRandomTilePalette(5);
    public static Main game;

    @Override
    public void create() {
        //batch = new SpriteBatch();
        game = this;
        this.setScreen(new MainMenu());
        
    }

    @Override
    public void setScreen(Screen screen) {
        var prev = this.screen;
        super.setScreen(screen);
        if (prev != null) {
            prev.dispose();
            System.gc();
        }
    }

    public static Color getBaseColorComp() {
        return Helper.getComplement(baseColor.cpy());
    }

    public static void setColor(Color color) {
        baseColor = color;
        Gdx.app.log(TAG, "set color to " + Main.baseColor.toString() + " complement: " + Main.getBaseColorComp());
    }

    public static Color getColor() {
        return baseColor;
    }

    public static TilePalette getPalette() {
        return palette;
    }

    public static void setPalette(TilePalette palette) {
        Main.palette = palette;
    }

    public static void setPalette(TileSet tileSet) {
        Main.palette = tileSet.palette;
    }

    

    // public static void switchScreen(Screen screen) {
    //     this.setScreen(screen);
    // }
    
}