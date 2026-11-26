package com.game.penrose.color;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;

public class TilePainter {
    private static final String TAG = TilePainter.class.getSimpleName();

    public static void colorByComparator(TileSet tiles, Color baseColor, ColorFunction colorFunction,
            Comparator<Tile> comparator, int colorLimit) {
        var uniqueTiles = new TreeSet<Tile>(comparator);
        uniqueTiles.addAll(tiles);

        if (colorLimit > 0 && colorLimit < uniqueTiles.size()) {
            Gdx.app.log(TAG, "Creating color palette with " + colorLimit + " colors");
        } else {
            Gdx.app.log(TAG, "Creating color palette with " + uniqueTiles.size() + " colors");
        }
        

        Color[] colorArray;
        if(uniqueTiles.size() > colorLimit && colorLimit > 0) {
            colorArray = colorFunction.defineColors(colorLimit, baseColor);
        } else {
            colorArray = colorFunction.defineColors(uniqueTiles.size(), baseColor);
        }

        var tilePalette = new TilePalette() {
            private final String TAG = TilePalette.class.getSimpleName();
            private final Color[] colors = colorArray;
            // private final Color color = baseColor;

            @Override
            public Color getColor(int colorID) {
                if (colorID < 0) {
                    Gdx.app.error(TAG,
                            "Warning: tried to get tile color from tile palette but colorId was not initialized");
                    return colors[0];
                }

                if (colorID >= colors.length) {
                    //return colors[colorID % colors.length];
                    return colors[(colorID / colors.length) % colors.length ];
                }

                return colors[colorID];
            }

            @Override
            public Color getBaseColor() {
                return baseColor;
            }
        };
        tiles.palette = tilePalette;

        var threads = new ArrayList<Thread>();
        int i = 0;
        for (Tile t : uniqueTiles) {
            Integer index = i;

            for (Tile tile : tiles) {
                if (comparator.compare(tile, t) == 0) {
                    tile.setColorID(index);
                }
                if (index == 0) {
                    tile.setPalette(tilePalette);
                }
            }

            i++;
        }

        do {
            threads.removeIf(thread -> {
                return !thread.isAlive();
            });
        } while (!threads.isEmpty());
    }

    public static void colorByArea(TileSet tiles, Color baseColor, ColorFunction colorFunction, int colorLimit) {
        colorByComparator(tiles, baseColor, colorFunction, (Tile o1, Tile o2) -> {
            float precision = 1;
            Float area1 = (float) Math.round(o1.area() * precision) / precision;
            Float area2 = (float) Math.round(o2.area() * precision) / precision;

            return area1.compareTo(area2);
        }, colorLimit);
    }

    public static void colorByMined(TileSet tiles, Color baseColor, ColorFunction colorFunction) {
        colorByComparator(tiles, baseColor, colorFunction, (Tile o1, Tile o2) -> {
            Float f1 = 0f, f2 = 0f;
            if (o1.isMined()) {
                f1 = 1f;
            }
            if (o2.isMined()) {
                f2 = 1f;
            }
            return f1.compareTo(f2);
        }, 0);
    }

    public static TilePalette getNonTilePalette(Color baseColor, ColorFunction colorFunction, int size) {
        return new TilePalette() {
            private final String TAG = TilePalette.class.getSimpleName();
            private final Color[] colors = colorFunction.defineColors(size, baseColor);

            @Override
            public Color getColor(int colorID) {
                if (colorID < 0) {
                    Gdx.app.error(TAG,
                            "Warning: tried to get tile color from tile palette but colorId was not initialized");
                    return colors[0];
                }

                if (colorID >= colors.length) {
                    //return colors[colorID % colors.length];
                    return colors[(colorID / colors.length) % colors.length ];
                }

                return colors[colorID];
            }

            @Override
            public Color getBaseColor() {
                return baseColor;
            }
            
        };
    }

}
