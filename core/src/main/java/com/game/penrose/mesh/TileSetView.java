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
import com.game.penrose.color.ColorFunctions;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;
import com.github.tommyettinger.colorful.oklab.ColorTools;

import space.earlygrey.shapedrawer.JoinType;
import space.earlygrey.shapedrawer.ShapeDrawer;

public class TileSetView implements Disposable {
    // private TileSet tiles;
    private final ShapeDrawer sd;
    private final BitmapFont font;
    private final Batch batch;
    private final float FONT_RES_MULT = 2;
    private final int FONT_SIZE = 24 * (int) FONT_RES_MULT;
    private final float FONT_SCALE = 1 / FONT_RES_MULT;
    private final Texture texture;
    private final String TAG = this.getClass().getSimpleName();

    public TileSetView(Batch batch) {
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);

        // this.tiles = tiles;
        sd = new ShapeDrawer(batch, region);
        this.batch = batch;

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("assets\\ui\\RaelaGrotesqueRegular-e9476.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = FONT_SIZE;

        font = generator.generateFont(parameter);
        generator.dispose();
        font.getData().scale(FONT_SCALE);

        // System.out.println("tsv init");
        Gdx.app.log(TAG,"initialized tileset view");
    }

    private boolean first = true;
    private Color smallTileColor, borderColor;

    public void draw(TileSet tiles) {

        if (first) {
            borderColor = getBorderColor(tiles);
            Gdx.app.log(TAG, "border color: " + borderColor);
            if (Helper.isBright(borderColor)) {
                smallTileColor = Helper.dim(borderColor, .2f);
            } else {
                smallTileColor = Helper.brighten(borderColor, .2f);
            }
            first = false;
        }

        for (Tile tile : tiles) {
            if (tile.isActive()) {

                if (tile.area() < Constants.MIN_MINEABLE_SIZE) {
                    sd.setColor(smallTileColor);
                } else {
                    sd.setColor(tile.getColor());
                }

                sd.filledPolygon(tile.getVertices());
                // sd.setColor(Color.WHITE);
                // sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);

            } else {
                sd.setColor(Color.GRAY);
                sd.filledPolygon(tile.getVertices());
                // sd.setColor(Color.BLACK);
                // sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);

                if (tile.getNearbyMines() > 0 && tile.area() >= Constants.MIN_MINEABLE_SIZE) {

                    var label = tile.getLabel(font, Color.WHITE, FONT_SCALE);
                    label.draw(batch, 1);

                }

            }
        }

        for (Tile tile : tiles) {
            if (tile.area() < Constants.MIN_MINEABLE_SIZE)
                continue;

            sd.setColor(borderColor);
            sd.polygon(tile.getVertices(), 3, JoinType.SMOOTH);

            if (tile.isFlagged()) {
                var flagView = tile.getFlagView();
                sd.setColor(borderColor);
                sd.filledPolygon(flagView[0]);

                sd.setColor(tile.getColor());
                sd.filledPolygon(flagView[1]);

            }
        }

        for (Tile tile : tiles) {
            if (tile.area() >= Constants.MIN_MINEABLE_SIZE)
                continue;

            sd.setColor(borderColor);
            sd.polygon(tile.getVertices(), 3, JoinType.SMOOTH);
        }

        sd.setColor(borderColor);
        sd.polygon(tiles.boundary, 5);

    }

    public void recolorBorders(TileSet tiles) {
        borderColor = getBorderColor(tiles);
        if (Helper.isBright(borderColor)) {
            smallTileColor = Helper.dim(borderColor, .2f);
        } else {
            smallTileColor = Helper.brighten(borderColor, .2f);
        }
    }

    @Override
    public void dispose() {
        font.dispose();
        texture.dispose();
    }

    private Color getBorderColor(TileSet tiles) {
        Color baseColor = tiles.palette.getBaseColor().cpy();

        float floatColor = ColorFunctions.getCompliment(ColorTools.fromColor(baseColor));
        return ColorTools.toColor(baseColor, floatColor);

        // Color baseColor = tiles.palette.getBaseColor();
        // var hsv = baseColor.toHsv(new float[3]);
        // return baseColor.cpy().fromHsv(
        // ColorFunctions.normalize(hsv[0] + 0, 360),
        // ColorFunctions.normalize(hsv[1] + 0, 1),
        // ColorFunctions.normalize(hsv[2] + .1f, 1)
        // );
    }

    // private Color getBoundaryColor(TileSet tiles) {
    //     // Color baseColor = tiles.palette.getBaseColor().cpy();

    //     // float floatColor =
    //     // ColorFunctions.getComplimendt(ColorTools.fromColor(baseColor));
    //     // return ColorTools.toColor(baseColor, floatColor);

    //     Color baseColor = tiles.palette.getBaseColor();
    //     var hsv = baseColor.toHsv(new float[3]);
    //     return baseColor.cpy().fromHsv(
    //             ColorFunctions.normalize(hsv[0] + 0, 360),
    //             ColorFunctions.normalize(hsv[1] + 0, 1),
    //             ColorFunctions.normalize(hsv[2] + .5f, 1));

    // }

}
