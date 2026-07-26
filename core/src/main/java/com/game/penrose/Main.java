package com.game.penrose;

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
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.color.ColorFunctions;
import com.game.penrose.color.TilePainter;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.mesh.TileSetView;
import com.game.penrose.pattern_generation.Collision;
import com.game.penrose.pattern_generation.Line;
import com.game.penrose.pattern_generation.PatternGenerator;
import com.github.tommyettinger.colorful.oklab.ColorTools;
import com.github.tommyettinger.colorful.oklab.Palette;

import space.earlygrey.shapedrawer.JoinType;
import space.earlygrey.shapedrawer.ShapeDrawer;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main implements ApplicationListener {
    private ShapeDrawer sd;
    // Batch batch;
    private Texture texture;
    private ScreenViewport viewport;
    //private FitViewport viewport;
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

    @Override
    public void create() {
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
        // viewport = new ExtendViewport(640, 480, camera);
        viewport = new ScreenViewport(camera);
        
        hideTiles = false;

        circle = new Circle(new Vector2(0, 0), 1000);
        // var circle2 = new Circle(new Vector2(0, 0), 200);

        pg = new PatternGenerator();

        int amount = 10;
        float disorder = 0;
        float offset = 50;
        try {
            pg.addLineGrid(8, 0, offset, disorder, amount, circle);
            pg.addLineGrid(5, 0, offset, 0, 3, circle);
            // pg.addLineRow(90, offset, 0, disorder, 10, circle);
            pg.colide();

            pg.constrain(150, 1000);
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

        TilePainter.colorByArea(tileSet, ColorTools.toColor(new Color(), Palette.BLUE_EYE),
                ColorFunctions.oklabLCH(ColorFunctions.linear(-.25f),
                        ColorFunctions.linear(.45f), ColorFunctions.linear(-.15f)));

        shownTiles = tileSet.size();
        // float[] vertices = { 100f, 100f, 200f, 100f, 200f, 200f, 100f, 200f };
        // float[] vertices = { 100f, 100f, 200f, 200f, 100f, 200f };
        // poly = new Tile(vertices, Color.BLUE);
        // tile = new Tile(vertices);
        // meshLoader = new MeshLoader();

        // try {
        // //tileSet = meshLoader.loadFromSVG(new File("C:\\git
        // repots\\PenroseMinesweeper\\assets\\9vjqJqzS"));
        // tileSet = meshLoader.loadFromSVG(new File("C:\\git
        // repots\\PenroseMinesweeper\\assets\\9vjqJqzS.svg"));
        // meshLoader.saveToSVG(tileSet, new File("C:\\git
        // repots\\PenroseMinesweeper\\assets", "save_to_svg_test"));
        // } catch (Exception e) {
        //
        // e.printStackTrace();
        // }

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
        // viewport.setWorldSize(width,height);
        
        // viewport.apply();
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
                                        + clickedTile.isActive() + ", number of neighbors is " + clickedTile.getNeighbors().size());
                    }
                    return true;
                }

                return false;
            }

        });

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
        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        sd.setColor(Color.WHITE);
        sd.circle(0, 0, circle.radius, 50);

        for (Line line : pg.getLineSet()) {
            sd.setColor(Color.WHITE);
            sd.line(line.start, line.end, 10);
        }

        for (Collision collision : pg.getCollisions()) {
            sd.setColor(Color.RED);
            sd.filledCircle(collision.position, 2);
        }

        sd.setColor(Color.BLUE);
        sd.filledCircle(0, 0, 20);

        // if (tileSet != null && !hideTiles) {
        // for (Tile tile : tileSet) {
        // if (tile.hashCode() <= shownTiles) {
        // if (tile.isActive()) {
        // sd.setColor(tile.getColor());
        // } else
        // sd.setColor(Color.WHITE);

        // sd.filledPolygon(tile.getVertices());
        // sd.setColor(Color.BLACK);
        // sd.polygon(tile.getVertices(), 5, JoinType.SMOOTH);
        // }
        // }
        // }

        // sd.setColor(Color.WHITE);
        // sd.polygon(tileSet.boundary, 5);

        if (tileSet != null && !hideTiles) {
            tsv.draw(tileSet);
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
        tsv.dispose();
    }
}