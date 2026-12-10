package com.game.penrose.ui;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.game.penrose.global.UITools;

public abstract class Menus {
    private static abstract class MenuAdapter implements PopUpMenuManager.PopUpMenu {
        protected Stage stage = new Stage(UITools.UI_VIEWPORT, UITools.UI_Batch);
        protected Table table = new Table();
        private InputProcessor input;
        protected boolean exit = false;

        public MenuAdapter() {
            table.setFillParent(true);
            table.add(getPane());
            stage.addActor(table);
        }

        protected abstract Actor getPane();

        @Override
        public Stage getStage() {
            return stage;
        }

        @Override
        public InputProcessor getInput() {
            return stage;
        }

        @Override
        public boolean exitCheck() {
            boolean b = exit;
            exit = false;
            return b;
        }

        @Override
        public void dispose() {
            stage.dispose();
        }

    }

    public static class PauseMenu extends MenuAdapter {
        // private VerticalGroup buttonPane = new VerticalGroup();

        @Override
        protected Actor getPane() {
            VerticalGroup buttonPane = new VerticalGroup();

            buttonPane.addActor(UITools.defaultTextButton("Resume", 1, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    System.out.println("Resume button pressed.");
                    exit = true;
                }
            }));

            

            buttonPane.pad(0, 10, 0, 10);

            return buttonPane;
        }

    }
}
