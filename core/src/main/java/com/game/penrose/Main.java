package com.game.penrose;

import java.io.File;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.game.penrose.mesh.MeshLoader;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;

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
    //private ExtendViewport viewport;
    private FitViewport viewport;
    private PolygonSpriteBatch batch;
    Polygon poly;
    private Tile tile;
    private MeshLoader meshLoader;
    private TileSet tileSet;
    private OrthographicCamera camera;
    private Stage stage;

    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_DEBUG);
        batch = new PolygonSpriteBatch();
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);
        sd = new ShapeDrawer(batch, region);
        camera = new OrthographicCamera();
        //viewport = new ExtendViewport(640, 480, camera);
        viewport = new FitViewport(640, 480, camera);
        
        

        float[] vertices = { 100f, 100f, 200f, 200f, 100f, 200f };
        poly = new Polygon(vertices);
        // tile = new Tile(vertices);
        meshLoader = new MeshLoader();

        try {
            tileSet = meshLoader.loadFromSVG(new File("C:\\git repots\\PenroseMinesweeper\\assets\\9vjqJqzS"));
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
        viewport.update(width, height);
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
                float scrollSpeedMult = 100;

                viewport.setWorldSize(
                    viewport.getWorldWidth() + amountY * scrollSpeedMult,
                    viewport.getWorldHeight() + amountY * scrollSpeedMult
                );

                viewport.apply();
                return true; 
            }
            
            @Override
            public boolean keyDown(int keycode) {
                return true;
            }
        });

        int moveSpeedMult = 10;

        if(Gdx.input.isKeyPressed(Input.Keys.W))
            camera.translate(0, moveSpeedMult);

        if(Gdx.input.isKeyPressed(Input.Keys.A))
            camera.translate(-1 * moveSpeedMult, 0);

        if(Gdx.input.isKeyPressed(Input.Keys.S))
            camera.translate(0, -1 * moveSpeedMult);

        if(Gdx.input.isKeyPressed(Input.Keys.D))
            camera.translate(moveSpeedMult, 0);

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

        for (Tile tile : tileSet) {
            sd.setColor(tile.getColor());
            sd.filledPolygon(tile.getVertices());
            sd.setColor(Color.BLACK);
            //sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);
        }
        sd.polygon(tileSet.boundary, 10, JoinType.SMOOTH);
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