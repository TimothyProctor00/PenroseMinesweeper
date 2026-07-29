package com.game.penrose.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.game.penrose.Main;
import com.game.penrose.global.UITools;

public class MainMenu extends ScreenAdapter {

    private Stage stage = new Stage(new ScreenViewport());
    private Table table = new Table();
    private VerticalGroup buttonPane = new VerticalGroup();
    private Texture bg = new Texture("assets\\BG3.png");
    private Main game;

    public MainMenu(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        super.show();
        Gdx.input.setInputProcessor(stage);

        buttonPane.addActor(UITools.defaultTextButton("New Game", new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                System.out.println("New Game");
                game.setScreen(new DifficultySelect(game));
            }
        }));

        buttonPane.addActor(UITools.defaultTextButton("Exit", new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                System.out.println("Exit");
                System.exit(200);
            }
        }));

        table.background(new Image(bg).getDrawable());
        table.setFillParent(true);
        table.add(buttonPane);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);

        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        super.dispose();

        stage.dispose();
        bg.dispose();
    }
}
