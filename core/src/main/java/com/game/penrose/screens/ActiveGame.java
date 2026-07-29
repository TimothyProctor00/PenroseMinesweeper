package com.game.penrose.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.Main;
import com.game.penrose.controllers.MSController;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.mesh.TileSetView;

import space.earlygrey.shapedrawer.ShapeDrawer;

public class ActiveGame extends ScreenAdapter {
    private Main game;
    private TileSet board;
    private PolygonSpriteBatch batch;
    private TileSetView tsv;
    private OrthographicCamera camera;
    private ScreenViewport viewport;
    private MSController minesweeper;

    public ActiveGame(Main game, TileSet board) {
        this.game = game;
        this.board = board;
    }

    @Override
    public void show() {
        super.show();

        batch = new PolygonSpriteBatch();
        tsv = new TileSetView(batch);
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);

        minesweeper = new MSController(board);

    }

    @Override
    public void render(float delta) {
        super.render(delta);

        ScreenUtils.clear(board.palette.getBaseColor());

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // batch.setColor(bgColor);
        // batch.draw(bg, 0 - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);
        // batch.draw(bg, BG_SIZE - BG_SIZE / 2, 0 - BG_SIZE / 2, BG_SIZE, BG_SIZE);

        tsv.draw(board);
        batch.end();
    }
}
