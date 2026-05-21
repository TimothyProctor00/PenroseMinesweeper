package com.game.penrose;

import java.io.File;
import java.util.ArrayList;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.game.penrose.mesh.MeshLoader;
import com.game.penrose.mesh.Tile;

import space.earlygrey.shapedrawer.JoinType;
import space.earlygrey.shapedrawer.ShapeDrawer;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main implements ApplicationListener {

    ShapeDrawer sd;
    // Batch batch;

    private Texture texture;
    private FitViewport viewport;

    private PolygonSpriteBatch batch;
    Polygon poly;
    Tile tile;

    private MeshLoader meshLoader;

    private ArrayList<Tile> tileMesh;

    private Camera camera;

    @Override
    public void create() {
        batch = new PolygonSpriteBatch();
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);
        sd = new ShapeDrawer(batch, region);

        viewport = new FitViewport(1000, 1000);
        camera = viewport.getCamera();

        float[] vertices = { 100f, 100f, 200f, 200f, 100f, 200f };
        poly = new Polygon(vertices);
        // tile = new Tile(vertices);
        meshLoader = new MeshLoader();

        try {
            tileMesh = meshLoader.loadFromSVG(new File("C:\\git repots\\PenroseMinesweeper\\assets\\9vjqJqzS"));
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height
        // are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a
        // normal size before updating.
        if (width <= 0 || height <= 0)
            return;

        // Resize your application here. The parameters represent the new window size.
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        // Draw your application here.
        input();
        logic();
        draw();
    }

    public void input() {

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                // Example: Zoom camera in/out
                //camera. += amountY * 0.1f;
                return true; // Return true to indicate the event was handled
            }
        });

    }

    public void logic() {

    }

    public void draw() {
        ScreenUtils.clear(Color.GRAY);

        // Gdx.gl.glBlendEquation( GL20.GL_FUNC_ADD );
        // Gdx.gl.glBlendFunc( GL20.GL_SRC_ALPHA, GL20.GL_ONE );

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        for (Tile tile : tileMesh) {
            sd.setColor(tile.getColor());
            sd.filledPolygon(tile.getVertices());
            sd.setColor(Color.BLACK);
            sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);
        }

        batch.end();
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void dispose() {
        // Destroy application's resources here.
        texture.dispose();
        batch.dispose();
    }
}