package com.game.penrose.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import space.earlygrey.shapedrawer.ShapeDrawer;

public abstract class BackgroundView implements Disposable {
    protected Batch batch = new PolygonSpriteBatch();
    protected ShapeDrawer sd;
    protected Viewport viewport = new ScreenViewport();
    protected Color color;
    protected float width, height;

    public BackgroundView(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        var texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);
        this.color = color;

        sd = new ShapeDrawer(batch, region);
        width = viewport.getWorldWidth();
        height = viewport.getWorldHeight();
    }

    public void draw(float delta) {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void resize(int width, int height) {

        viewport.update(width, height, true);
        this.width = width;
        this.height = height;
    }

    public static class BackgroundImage extends BackgroundView {
        private Texture bg = new Texture("assets\\BG3.png");
        // private Stage stage = new Stage(viewport);
        // private Table table = new Table();

        public BackgroundImage(Color color) {
            super(color);

            // var image = new Image(bg);
            // image.setColor(color);

            // table.background(image.getDrawable());
            // table.setFillParent(true);
            // stage.addActor(table);

        }

        @Override
        public void draw(float delta) {
            super.draw(delta);
            batch.begin();
            batch.setColor(color);
            batch.draw(bg, 0, 0, width, height);
            batch.end();
        }

        @Override
        public void dispose() {
            bg.dispose();
        }

    }
}
