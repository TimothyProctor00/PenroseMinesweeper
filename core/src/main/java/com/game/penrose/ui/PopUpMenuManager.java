package com.game.penrose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Disposable;

public class PopUpMenuManager implements Disposable{
    private final InputProcessor defaultInput;
    private PopUpMenu menu = null;

    public PopUpMenuManager(InputProcessor defaultInput) {
        this.defaultInput = defaultInput;
    }

    public void setMenu(PopUpMenu menu) {
        // dispose();
        this.menu = menu;
        Gdx.input.setInputProcessor(menu.getInput());
    }

    public void draw(float delta) {
        if (menu == null) return;
        menu.getStage().act(delta);
        menu.getStage().draw();

        if (menu.exitCheck()) {
            Gdx.input.setInputProcessor(defaultInput);
            menu = null;
        }
    }

    public interface PopUpMenu extends Disposable{
        public Stage getStage();
        public InputProcessor getInput();
        public boolean exitCheck();
    }

    @Override
    public void dispose() {
        if (menu != null) {
            menu.dispose();
        }
    }
    
    
}
