package com.game.penrose.mesh;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.FloatArray;
import com.game.penrose.pattern_generation.PatternGenerator;

public abstract class TileSetTests {

    public static boolean selfIntersect(TileGrid tiles) {

        for (Tile tile : tiles) {
            var poly = new Polygon(tile.getTransformedVertices());
            var center = poly.getCentroid(new Vector2());
            poly.setOrigin(center.x, center.y);
            poly.scale(-.01f);

            for (Tile tile2 : tiles.getSearchSpace(center, 1)) {
                if (tile.equals(tile2))
                    continue;
                if (Intersector.intersectPolygons(new FloatArray(poly.getTransformedVertices()),
                        new FloatArray(tile2.getTransformedVertices()))) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean holesExist(TileGrid tiles, PatternGenerator pg) {
        return tiles.size() == pg.getCollisions().size();
    }

    public static boolean boundayMiscalc(TileSet tiles) {
        var poly = new Polygon(tiles.boundary.getVertices());
        var center = poly.getCentroid(new Vector2());
        poly.setOrigin(center.x, center.y);
        poly.scale(.05f);
        for (Tile tile : tiles) {
            if (Intersector.intersectPolygonEdges(new FloatArray(poly.getTransformedVertices()),
                    new FloatArray(tile.getTransformedVertices()))) {
                return true;
            }
        }
        return false;
    }
}
