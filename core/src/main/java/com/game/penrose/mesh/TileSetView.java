package com.game.penrose.mesh;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Disposable;
import com.game.penrose.helpers.Constants;

import space.earlygrey.shapedrawer.JoinType;
import space.earlygrey.shapedrawer.ShapeDrawer;

public class TileSetView implements Disposable {
    // private TileSet tiles;
    private ShapeDrawer sd;
    private BitmapFont font;
    private Batch batch;
    private final int FONT_SCALE = 24;

    public TileSetView(Batch batch) {
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        var texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);

        // this.tiles = tiles;
        sd = new ShapeDrawer(batch, region);
        this.batch = batch;

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("assets\\ui\\RaelaGrotesqueRegular-e9476.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = FONT_SCALE;
        font = generator.generateFont(parameter); 
        generator.dispose(); 
    }

    public void draw(TileSet tiles) {
        for (Tile tile : tiles) {
            if (tile.isActive()) {
                // if (tile.hashCode() <= shownTiles) {

                sd.setColor(tile.getColor());

                sd.filledPolygon(tile.getVertices());
                sd.setColor(Color.BLACK);
                sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);
                // }
            } else {
                sd.setColor(Color.GRAY);
                sd.filledPolygon(tile.getVertices());
                sd.setColor(Color.BLACK);
                sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);

                if (tile.getNearbyMines() > 0 && tile.area() >= Constants.MIN_MINEABLE_SIZE) {
                    var center = tile.getCenter();
                    font.setColor(Color.WHITE);
                    // font.getData().setScale(FONT_SCALE);
                    font.draw(batch, "" + tile.getNearbyMines(), center.x, center.y);
                }
            }
        }
        sd.setColor(Color.WHITE);
        sd.polygon(tiles.boundary, 5);
    }

    @Override
    public void dispose() {
        font.dispose();
    }

}
