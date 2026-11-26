package com.game.penrose.controllers;

import com.badlogic.gdx.graphics.Color;
import com.game.penrose.color.ColorFunction;
import com.game.penrose.color.ColorFunctions;
import com.game.penrose.color.TilePainter;
import com.game.penrose.color.TilePalette;
import com.game.penrose.controllers.Raffle.RaffleItem;
import com.game.penrose.global.Helper;
import com.game.penrose.mesh.TileSet;


public class ColorRandomizationController{
    private Raffle<PaletteGenerator> painterRaffle = new Raffle<>();
    private Raffle<ColorFunctionFactory> colorRaffle = new Raffle<>();
    private Color baseColor;

    public ColorRandomizationController(Color baseColor) {
        this.baseColor = baseColor;
        colorRaffle.add(new Palette1());
        colorRaffle.add(new Palette2());

        painterRaffle.add(new PaintByArea(colorRaffle));
    }

    public void applyRandomPallette(TileSet board) {
        painterRaffle.peek().paintTiles(board);
    }

    public TilePalette getRandomTilePalette(int size) {
        return TilePainter.getNonTilePalette(baseColor, colorRaffle.peek().getColorFunction(), size);
    }

    public static abstract class PaletteGenerator implements RaffleItem{
        @SuppressWarnings("unused")
        private Raffle<ColorFunctionFactory> colorRaffle;
        protected int colors = Helper.randomIntBetween(3, 6);
        public abstract void paintTiles(TileSet board);

        public PaletteGenerator(Raffle<ColorFunctionFactory> colorRaffle) {
            this.colorRaffle = colorRaffle;
        }
    } 

    public class PaintByArea extends PaletteGenerator {

        public PaintByArea(Raffle<ColorFunctionFactory> colorRaffle) {
            super(colorRaffle);
        }

        @Override
        public int getTickets() {
            return 5;
        }

        @Override
        public RaffleItem newInstance() {
            return new PaintByArea(colorRaffle);
        }

        @Override
        public void paintTiles(TileSet board) {
            TilePainter.colorByArea(board, baseColor, colorRaffle.peek().getColorFunction(), colors);
        }
        
    }

    public static abstract class ColorFunctionFactory implements RaffleItem{
        public abstract ColorFunction getColorFunction();
    }

    public class Palette1 extends ColorFunctionFactory{

        @Override
        public int getTickets() {
            return 1;
        }

        @Override
        public RaffleItem newInstance() {
            return new Palette1();
        }

        @Override
        public ColorFunction getColorFunction() {
            return ColorFunctions.oklabLCH(
                ColorFunctions.linear(-.25f), 
                ColorFunctions.linear(.45f), 
                ColorFunctions.linear(-.15f)
            );
        }
        
    }

    public class Palette2 extends ColorFunctionFactory{

        @Override
        public int getTickets() {
            return 1;
        }

        @Override
        public RaffleItem newInstance() {
            return new Palette2();
        }

        @Override
        public ColorFunction getColorFunction() {
            return ColorFunctions.oklabLCH(
                ColorFunctions.linearWithCompliment(-.25f), 
                ColorFunctions.linear(.45f), 
                ColorFunctions.linear(-.15f)
            );
        }
        
    }

    


}
