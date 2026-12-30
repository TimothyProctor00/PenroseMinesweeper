package com.game.penrose.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.Main;
import com.game.penrose.controllers.ColorRandomizationController;
import com.game.penrose.controllers.Loaders;
import com.game.penrose.controllers.MSController;
import com.game.penrose.controllers.MSController.FailEvent;
import com.game.penrose.controllers.MSController.WinEvent;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.mesh.TileSetView;
import com.game.penrose.ui.ActiveGameHUD;
import com.game.penrose.ui.Menus;
import com.game.penrose.ui.Menus.EndConditionPopup;
import com.game.penrose.ui.PopUpMenuManager;
import com.game.penrose.views.BackgroundView;
import com.game.penrose.views.BackgroundView.BackgroundImage;

public class ActiveGame extends ScreenAdapter {
    private Main game;
    private TileSet board;
    private Constants.Difficulty difficulty;
    private PolygonSpriteBatch batch;
    private TileSetView tsv;
    private OrthographicCamera camera;
    private ScreenViewport viewport;
    private MSController minesweeper;
    private ScreenInputAdapter controls = new ScreenInputAdapter();
    private BackgroundView.BackgroundImage bg;
    private ActiveGameHUD agh;

    private final PopUpMenuManager pmm = new PopUpMenuManager(controls);
    private PopUpMenuManager.PopUpMenu pauseMenu = new Menus.PauseMenu(this);
    private Menus.EndConditionPopup gameEndMenu = new EndConditionPopup(this);

    private final String TAG = this.getClass().getTypeName();

    public ActiveGame(Main game, TileSet board, Constants.Difficulty difficulty) {
        this.game = game;
        this.board = board;
        this.difficulty = difficulty;
    }

    @Override
    public void show() {
        super.show();

        batch = new PolygonSpriteBatch();
        tsv = new TileSetView(batch);
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);

        Gdx.input.setInputProcessor(controls);
        agh = new ActiveGameHUD(batch, board.palette);
        minesweeper = new MSController(board, agh.hudInfo);

        camera.translate(board.boundary.getCentroid(new Vector2()));
        Main.setColor(board.palette.getBaseColor());
        Main.setPalette(board);
        bg = new BackgroundImage(board.palette.getBaseColor());
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        processControls();
        agh.update();
        draw(delta);

    }

    private void draw(float delta) {
        ScreenUtils.clear(board.palette.getBaseColor());
        bg.draw(delta);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // batch.setColor(bgColor);
        // batch.draw(bg, 0 - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);
        // batch.draw(bg, BG_SIZE - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);

        tsv.draw(board);
        batch.end();
        agh.draw(delta);

        pmm.draw(delta);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        bg.resize(width, height);
        viewport.update(width, height);
        agh.resize(width, height);
    }

    @Override
    public void dispose() {
        super.dispose();

        batch.dispose();
        tsv.dispose();
        bg.dispose();
        agh.dispose();
        pmm.dispose();
        pauseMenu.dispose();
        gameEndMenu.dispose();

    }

    public void recolor() {
        Main.setColor(Helper.randomColor());
        var crc = new ColorRandomizationController(Main.getColor());
        crc.applyRandomPallette(board);
        bg.setColor(Main.getColor());
        tsv.recolorBorders(board);

        Main.setPalette(board);

        boolean paused = pmm.getMenu() == pauseMenu;
        
        pauseMenu.dispose();
        gameEndMenu.dispose();

        pauseMenu = new Menus.PauseMenu(this);
        gameEndMenu = new EndConditionPopup(this);
        
        System.gc();
        if(paused) pmm.setMenu(pauseMenu);


    }

    public void newBoard() {
        Gdx.app.log(TAG, "Generating new tileset.");
        game.setScreen(new LoadingScreen(game, Loaders.loadGameDifficulty(difficulty)));
    }

    public void processControls() {

        if (Gdx.input.isButtonJustPressed(Input.Keys.B)) {
            // System.out.println("button pressed");
            game.setScreen(new MainMenu());
        }
    }

    private class ScreenInputAdapter extends InputAdapter {
        private ClickInfo clickInfo = null;

        private class ClickInfo {
            public float[] screenPos, gamePos;
            public final long clickTime = System.currentTimeMillis();
            public int button;
            public boolean dragged = false;
            private final float DRAG_SCALE = 1f;

            public ClickInfo(int x, int y, int button) {
                this.screenPos = new float[] { x, y };
                var v = viewport.unproject(new Vector2(x, y));
                this.gamePos = new float[] { v.x, v.y};
                this.button = button;
            }

            public long timeHeld() {
                return System.currentTimeMillis() - clickTime;
            }

            public float dragDistance(int x, int y) {
                var startPos = new Vector2(screenPos[0], screenPos[1]);
                var currentPos = new Vector2(x, y);
                return startPos.dst(currentPos);
            }

            public float[] amountDragged(int x, int y) {
                return new float[] { x - screenPos[0], y - screenPos[1] };
            }

            public Vector2 dragVector(int x, int y) {
                var result = new Vector2((x - screenPos[0]) * DRAG_SCALE * -1, (y - screenPos[1]) * DRAG_SCALE);
                return unprojectDragVector(result);
                // var pos = viewport.unproject(new Vector2(x, y));
                // return new Vector2((gamePos[0] - pos.x) * DRAG_SCALE, (gamePos[1] - pos.y) * DRAG_SCALE).scl(1);
            }

            public void setPosition(int x, int y) {
                screenPos = new float[] { x, y };
                var pos = viewport.unproject(new Vector2(x, y));
                gamePos = new float[] {pos.x, pos.y};
            }

            public Vector2 unprojectDragVector(Vector2 vector) {
                return vector.scl(viewport.getWorldWidth() / viewport.getScreenWidth()
                    , viewport.getWorldHeight() / viewport.getScreenHeight()
                );
            }

        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            clickInfo = new ClickInfo(screenX, screenY, button);

            return super.touchDown(screenX, screenY, pointer, button);
        }

        @Override
        public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            if (clickInfo == null) return super.touchUp(screenX, screenY, pointer, button);
            if (!clickInfo.dragged) {
                var pos = viewport.unproject(new Vector2(screenX, screenY));

                if (button == Input.Buttons.LEFT) {
                    try {
                        minesweeper.sweep(pos);
                    } catch (FailEvent e) {
                        Gdx.app.log(TAG, "game loss");
                        gameEndMenu.setCondition(false);
                        pmm.setMenu(gameEndMenu);
                        //game.setScreen(new MainMenu());
                    }
                }

                if (button == Input.Buttons.RIGHT) {
                    try {
                        minesweeper.flag(pos);
                    } catch (WinEvent e) {
                        Gdx.app.log(TAG, "Victory");
                        gameEndMenu.setCondition(true);
                        pmm.setMenu(gameEndMenu);
                        // game.setScreen(new MainMenu());
                    }
                }

            }
            clickInfo = null;
            return super.touchUp(screenX, screenY, pointer, button);
        }

        @Override
        public boolean touchDragged(int screenX, int screenY, int pointer) {
            camera.translate(clickInfo.dragVector(screenX, screenY));
            
            // var v = clickInfo.dragVector(screenX, screenY);
            // var v2 = viewport.unproject(new Vector2(screenX, screenY));
            // System.out.println("(" + screenX + ", " + screenY + ") " + v + v2);

            if (clickInfo.dragDistance(screenX, screenY) > 1)
                clickInfo.dragged = true;
            clickInfo.setPosition(screenX, screenY);
            return super.touchDragged(screenX, screenY, pointer);
        }

        @Override
        public boolean scrolled(float amountX, float amountY) {

            float scrollSpeedMult = 100;

            viewport.setWorldSize(
                    viewport.getWorldWidth() + amountY * scrollSpeedMult * viewport.getWorldWidth() * .001f,
                    viewport.getWorldHeight() + amountY * scrollSpeedMult * viewport.getWorldHeight() * .001f);
            // viewport.apply();
            return true;
        }

        @Override
        public boolean keyDown(int keycode) {
            if (keycode == Input.Keys.P) {
                // System.out.println("button pressed");
                game.setScreen(new MainMenu());
            }

            if (keycode == Input.Keys.ESCAPE) {
                // System.out.println("escape button pressed");
                pmm.setMenu(pauseMenu);
            }

            return super.keyDown(keycode);
        }

    }
}
