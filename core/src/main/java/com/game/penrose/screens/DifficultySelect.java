package com.game.penrose.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.game.penrose.Main;
import com.game.penrose.controllers.Loaders;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Helper;
import com.game.penrose.global.UITools;
import com.game.penrose.views.BackgroundView.BackgroundImage;

public class DifficultySelect extends ScreenAdapter {
    private Stage stage = new Stage(UITools.UI_VIEWPORT, UITools.UI_Batch);
    private Table table = new Table();
    private VerticalGroup buttonPane = new VerticalGroup();
    //private Texture bg = new Texture("assets\\BG3.png");
    private BackgroundImage bg = new BackgroundImage(Main.getColor());
    private Main game;
    private String TAG = this.getClass().getSimpleName();

    public DifficultySelect(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        super.show();
        Gdx.input.setInputProcessor(stage);

        buttonPane.addActor(UITools.defaultTextButton("Easy", 1, new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Main.setColor(Helper.randomColor());
                game.setScreen(new LoadingScreen(game, Loaders.loadGameDifficulty(Constants.Difficulty.easy)));
            }
        }));

        buttonPane.addActor(UITools.defaultTextButton("Medium", 2, new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Main.setColor(Helper.randomColor());
                game.setScreen(new LoadingScreen(game, Loaders.loadGameDifficulty(Constants.Difficulty.medium)));
            }
        }));

        buttonPane.addActor(UITools.defaultTextButton("Hard", 3, new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Main.setColor(Helper.randomColor());
                game.setScreen(new LoadingScreen(game, Loaders.loadGameDifficulty(Constants.Difficulty.hard)));
            }
        }));

        buttonPane.addActor(UITools.defaultTextButton("Back", 4, new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenu(game));
            }
        }));

        buttonPane.pad(0, 10, 0, 10);
        //table.background(new Image(bg).getDrawable());
        table.setFillParent(true);
        table.add(buttonPane);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        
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
