package com.game.penrose.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.color.ColorFunctions;
import com.game.penrose.color.TilePainter;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.mesh.TileSetView;
import com.game.penrose.pattern_generation.PatternGenerator;
import com.game.penrose.Logger;
import com.github.tommyettinger.colorful.oklab.ColorTools;
import com.github.tommyettinger.colorful.oklab.Palette;

import space.earlygrey.shapedrawer.ShapeDrawer;

public class OldMain implements Screen{
    
    private static final int BG_SIZE = 40000;
    private ShapeDrawer sd;
    // Batch batch;
    private Texture texture;
    private Texture bg;
    private ScreenViewport viewport;
    // private FitViewport viewport;
    private PolygonSpriteBatch batch;
    // private Tile poly;
    // private Tile tile;
    // private MeshLoader meshLoader;
    private TileSet tileSet;
    private OrthographicCamera camera;
    // private Stage stage;
    private PatternGenerator pg;
    private boolean hideTiles;
    private Logger logger;
    private Thread loggingThread;
    private Circle circle;
    private TileSetView tsv;

    private int shownTiles;
    private Color bgColor;

    private Stage stage;
    private InputAdapter inGameInputProcessor;
    private Table table;

    @Override
    public void show() {
        logger = new Logger("logs.txt", Thread.currentThread());
        loggingThread = new Thread(logger);
        Gdx.app.setApplicationLogger(logger);
        Gdx.app.setLogLevel(Application.LOG_DEBUG);
        loggingThread.start();

        batch = new PolygonSpriteBatch();
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        texture = new Texture(pixmap);
        pixmap.dispose();
        tsv = new TileSetView(batch);

        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);
        sd = new ShapeDrawer(batch, region);
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);

        hideTiles = false;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);


        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        TextButton button = new TextButton("button", new Skin(new FileHandle("assets\\ui\\uiskin.json")));
        table.add(button);

        bg = new Texture(Gdx.files.internal("assets/BG4.png"));
        circle = new Circle(new Vector2(0, 0), 1000);

        pg = new PatternGenerator(circle);

        int amount = 9;
        float disorder = 0;
        float offset = 50;
        try {
            pg.addLineGrid(8, 0, offset, disorder, amount);
            // pg.addLineGrid(5, 0, offset, 0, 3, circle);
            // pg.addLineRow(90, offset, 0, disorder, 10, circle);
            pg.colide();

            // pg.constrain(150, 1000);
        } catch (Exception e) {
            Gdx.app.log("main", e.getMessage(), e);
            // try {
            // e.printStackTrace(new PrintWriter(Gdx.files.local("exc.txt").file()));
            // } catch (FileNotFoundException e1) {
            // e1.printStackTrace();
            // }
        }

        try {
            tileSet = new TileSet(pg.createTileSet());
        } catch (Exception e) {
            Gdx.app.log("main", e.getMessage(), e);
            // try {
            // e.printStackTrace(new PrintWriter(Gdx.files.local("exc.txt").file()));
            // } catch (FileNotFoundException e1) {
            // e1.printStackTrace();
            // }
        }

        TilePainter.colorByArea(tileSet, ColorTools.toColor(new Color(), Palette.ARMY_GREEN),
                ColorFunctions.oklabLCH(ColorFunctions.linear(-.25f),
                        ColorFunctions.linear(.45f), ColorFunctions.linear(-.15f)), 0);

        shownTiles = tileSet.size();

        bgColor = tileSet.palette.getBaseColor().cpy();
        bgColor.a = .5f;

        inGameInputProcessor = new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                float scrollSpeedMult = 100;

                viewport.setWorldSize(
                        viewport.getWorldWidth() + amountY * scrollSpeedMult * viewport.getWorldWidth() * .001f,
                        viewport.getWorldHeight() + amountY * scrollSpeedMult * viewport.getWorldHeight() * .001f);

                viewport.apply();
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button == Input.Buttons.LEFT) {
                    Vector3 worldCoordinates = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                    viewport.unproject(worldCoordinates);
                    Vector2 mousePos = new Vector2(worldCoordinates.x, worldCoordinates.y);
                    Gdx.app.debug("main", "clicked:" + mousePos);

                    var clickedTile = tileSet.findTileAtPoint(mousePos);
                    if (clickedTile != null) {
                        clickedTile.toggleActive();
                        Gdx.app.debug("main",
                                "Clicked tile: " + clickedTile + " area: " + clickedTile.area() + ", set active to "
                                        + clickedTile.isActive() + ", number of neighbors is "
                                        + clickedTile.getNeighbors().size());
                    }
                    return true;
                }

                return false;
            }

        };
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
        stage.getViewport().update(width, height, true);
        // viewport.setWorldSize(width,height);

        // viewport.apply();
    }

    @Override
    public void render(float delta) {
        // Draw your application here.
        input();
        logic();
        draw();
    }

    public void input() {

        // Gdx.input.setInputProcessor();

        int moveSpeedMult = 10;
        // float rotationSpeed = 1f;
        // float scaleSpeed = .001f;

        // move camera
        if (Gdx.input.isKeyPressed(Input.Keys.W))
            camera.translate(0, moveSpeedMult);

        if (Gdx.input.isKeyPressed(Input.Keys.A))
            camera.translate(-1 * moveSpeedMult, 0);

        if (Gdx.input.isKeyPressed(Input.Keys.S))
            camera.translate(0, -1 * moveSpeedMult);

        if (Gdx.input.isKeyPressed(Input.Keys.D))
            camera.translate(moveSpeedMult, 0);

        // tranlate tile
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            // tileSet.translate(new Vector2(moveSpeedMult, 0));
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            // tileSet.translate(new Vector2(-1 * moveSpeedMult, 0));
        }

        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            // tileSet.translate(new Vector2(0, moveSpeedMult));
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            tileSet.translate(new Vector2(0, -1 * moveSpeedMult));
        }

        // rotate tile
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT_BRACKET)) {
            // tileSet.rotate(-1*rotationSpeed);
            // poly.rotate(-1*rotationSpeed);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT_BRACKET)) {
            // tileSet.rotate(rotationSpeed);
            // poly.rotate(rotationSpeed);
        }

        // scale tile
        if (Gdx.input.isKeyPressed(Input.Keys.EQUALS)) {
            // tileSet.scale(scaleSpeed);
            // poly.scale(scaleSpeed);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
            // tileSet.scale(-1*scaleSpeed);
            // poly.scale(-1 * scaleSpeed);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            hideTiles = !hideTiles;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            shownTiles++;
            Math.clamp(shownTiles, 0, tileSet.size());
            System.out.println(shownTiles);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            shownTiles--;
            Math.clamp(shownTiles, 0, tileSet.size());
            System.out.println(shownTiles);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            shownTiles += 10;
            Math.clamp(shownTiles, 0, tileSet.size());
            // System.out.println(shownTiles);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            shownTiles -= 10;
            Math.clamp(shownTiles, 0, tileSet.size());
            System.out.println(shownTiles);
            // Gdx.app.debug("Main", "" + shownTiles);
        }

        if (Gdx.input.isKeyJustPressed(Input.Buttons.LEFT)) {
            Vector3 worldCoordinates = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(worldCoordinates);
            Vector2 mousePos = new Vector2(worldCoordinates.x, worldCoordinates.y);
            Gdx.app.debug("main", "clicked:" + mousePos);

            var clickedTile = tileSet.findTileAtPoint(mousePos);
            if (clickedTile != null) {
                clickedTile.toggleActive();
                Gdx.app.debug("main", "Clicked tile: " + clickedTile + " set active to " + clickedTile.isActive());
            }
        }

    }

    public void logic() {

    }

    public void draw() {
        float delta = Gdx.graphics.getDeltaTime();
        ScreenUtils.clear(tileSet.palette.getBaseColor());

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        batch.setColor(bgColor);
        batch.draw(bg, 0 - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);

        batch.draw(bg, BG_SIZE - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);
        // sd.setColor(Color.WHITE);
        // sd.circle(0, 0, circle.radius, 50);

        // for (Line line : pg.getLineSet()) {
        // sd.setColor(Color.WHITE);
        // sd.line(line.start, line.end, 10);
        // }

        // for (Collision collision : pg.getCollisions()) {
        // sd.setColor(Color.RED);
        // sd.filledCircle(collision.position, 2);
        // }

        // sd.setColor(Color.BLUE);
        // sd.filledCircle(0, 0, 20);

        if (tileSet != null && !hideTiles) {
            tsv.draw(tileSet);
        }

        batch.end();

        stage.act(delta);
        stage.draw();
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
        tsv.dispose();
        bg.dispose();
        stage.dispose();
    }

    @Override
    public void hide() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'hide'");
    }
}
