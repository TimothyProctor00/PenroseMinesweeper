package com.game.penrose.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.Main;
import com.game.penrose.controllers.LoadingTask;
import com.game.penrose.global.UITools;
import com.game.penrose.views.BackgroundView.BackgroundImage;

public class LoadingScreen extends ScreenAdapter{
    private Main game;
    private Screen nextScreen;
    private LoadingTask<?> loadingTask;
    private Thread thread;

    private Stage stage = new Stage(new ScreenViewport());
    //private Texture bg = new Texture("assets\\BG3.png");
    private Table table = new Table();
    private VerticalGroup vertPane = new VerticalGroup();
    private ProgressBar progressBar;
    private BackgroundImage bg = new BackgroundImage(Main.getColor());

    public LoadingScreen(Main game, LoadingTask<?> loadingTask) {
        this.game = game;
        this.loadingTask = loadingTask;
        thread = new Thread(loadingTask, "loading thread");
        progressBar = new ProgressBar(0, loadingTask.loadState.totalTasks, 1, false, UITools.SKIN);
        
    }

    @Override
    public void show() {
        super.show();
        Gdx.input.setInputProcessor(null);

        thread.start();
        vertPane.addActor(progressBar);

        table.setFillParent(true);
        //table.background(new Image(bg).getDrawable());
        table.add(vertPane);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        logic();
        draw(delta);
    }

    public void logic() {
        if(loadingTask.loadState.finished) {
            loadingTask.nextScreen(game);
        }
        progressBar.setValue(loadingTask.loadState.currentTaskNum);
    }

    public void draw(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        bg.draw(delta);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        bg.resize(width, height);
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        super.dispose();

        stage.dispose();
        bg.dispose();
    }

}
