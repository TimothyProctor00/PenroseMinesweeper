package com.game.penrose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.utils.Disposable;

public class PopUpMenuManager implements Disposable {
    private final InputProcessor defaultInput;
    private PopUpMenu menu = null;

    public PopUpMenuManager(InputProcessor defaultInput) {
        this.defaultInput = defaultInput;
    }

    public void setMenu(PopUpMenu menu) {
        // dispose();
        this.menu = menu;
        Gdx.input.setInputProcessor(menu);
    }

    public void draw(float delta) {
        if (menu == null) return;
        menu.act(delta);
        menu.draw();

        if (menu.exitCheck()) {
            Gdx.input.setInputProcessor(defaultInput);
            menu = null;
        }
    }

    public interface PopUpMenu extends Disposable, InputProcessor{
        // public Stage getStage();
        public void draw();
        public void act(float delta);
        // public InputProcessor getInput();
        public boolean exitCheck();
    }

    @Override
    public void dispose() {
        menu = null;
        // if (menu != null) {
        //     menu.dispose();
        // }
    }

    public PopUpMenu getMenu() {
        return menu;
    }
    
    
}
