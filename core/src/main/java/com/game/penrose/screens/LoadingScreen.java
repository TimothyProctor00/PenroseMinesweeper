package com.game.penrose.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.game.penrose.Main;
import com.game.penrose.controllers.LoadingTask;

public class LoadingScreen extends ScreenAdapter{
    private Main game;
    private Screen nextScreen;
    private LoadingTask<?> loadingTask;
    private Thread thread;

    public LoadingScreen(Main game, LoadingTask<?> loadingTask) {
        this.game = game;
        this.loadingTask = loadingTask;
        thread = new Thread(loadingTask, "loading thread");

        
    }

    @Override
    public void show() {
        super.show();

        thread.start();
    }

}
