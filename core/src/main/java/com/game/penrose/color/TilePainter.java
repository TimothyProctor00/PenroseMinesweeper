package com.game.penrose.color;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;

public class TilePainter {

    public static void colorByComparator(TileSet tiles, Color baseColor, float range, ColorFunction colorFunction, Comparator<Tile> comparator) {
        var uniqueTiles = new TreeSet<Tile>(comparator);
        uniqueTiles.addAll(tiles);

        var tilePalette = new TilePalette() {
            private final String TAG = TilePalette.class.getSimpleName();
            private final Color[] colors = colorFunction.defineColors(uniqueTiles.size(), baseColor, range);

            @Override
            public Color getColor(int colorID) {
                if(colorID < 0) {
                    Gdx.app.error(TAG, "Warning: tried to get tile color from tile palette but colorId was not initialized");
                    return colors[0];
                }

                if(colorID >= colors.length) {
                    return colors[colorID % colors.length];
                }

                return colors[colorID];
            }
        };

        var threads = new ArrayList<Thread>();
        int i = 0;
        for (Tile t : uniqueTiles) {
            Integer index = i;
            Thread thread = new Thread(() -> {

                for (Tile tile : tiles) {
                    if (tile.area() == t.area()) {
                        tile.setColorID(index);
                    }
                    if (index == 0){
                        tile.setPalette(tilePalette);
                    }
                }

            });
            thread.start();
            threads.add(thread);
            i++;
        }

        do {
            threads.removeIf(thread -> {
                return !thread.isAlive();
            });
        } while (!threads.isEmpty());
    }

    public static void colorByArea(TileSet tiles, Color baseColor, float range, ColorFunction colorFunction) {
        colorByComparator(tiles, baseColor, range, colorFunction, (Tile o1, Tile o2) -> {
            Float area1 = o1.area();
            Float area2 = o2.area();

            return area1.compareTo(area2);
        });
    }

}
