package com.game.penrose.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.game.penrose.Main;
import com.game.penrose.global.UITools;
import com.game.penrose.screens.ActiveGame;
import com.game.penrose.screens.MainMenu;

public abstract class Menus {
    private static abstract class MenuAdapter extends Stage implements PopUpMenuManager.PopUpMenu {
        protected Table table = new Table();
        protected boolean exit = false;

        public MenuAdapter() {
            super(UITools.UI_VIEWPORT, UITools.UI_Batch);
            table.setFillParent(true);
            table.add(getPane());
            addActor(table);
        }

        protected abstract Actor getPane();

        @Override
        public boolean exitCheck() {
            boolean b = exit;
            exit = false;
            return b;
        }
    }

    public static class PauseMenu extends MenuAdapter {
        private final ActiveGame ag;
        // private VerticalGroup buttonPane = new VerticalGroup();

        public PauseMenu(ActiveGame activeGame) {
            super();
            ag = activeGame;
        }

        @Override
        protected Actor getPane() {
            VerticalGroup buttonPane = new VerticalGroup();

            buttonPane.addActor(UITools.defaultTextButton("Resume", 1, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Resume button pressed.");
                    exit = true;
                }
            }));

            buttonPane.addActor(UITools.defaultTextButton("Change Color", 2, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Change Color button pressed.");
                    ag.recolor();
                }
            }));

            buttonPane.addActor(UITools.defaultTextButton("New Board", 3, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Change Color button pressed.");
                    ag.newBoard();
                }
            }));

            buttonPane.addActor(UITools.defaultTextButton("Exit Game", 4, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Exit button pressed.");
                    exit = true;
                    Main.game.setScreen(new MainMenu());
                }
            }));

            buttonPane.pad(0, 10, 0, 10);
            return buttonPane;
        }

        @Override
        public boolean keyDown(int keyCode) {
            if (keyCode == Input.Keys.ESCAPE) {
                exit = true;
            }
            return super.keyDown(keyCode);
        }

    }

    public static class EndConditionPopup extends MenuAdapter {
        private final ActiveGame ag;
        private boolean win = false;

        public EndConditionPopup(ActiveGame ag) {
            this.ag = ag;
        }

        public void setCondition(boolean win) {
            this.win = win;
        }

        @Override
        protected Actor getPane() {
            VerticalGroup buttonPane = new VerticalGroup();

            buttonPane.addActor(UITools.defaultLabel(win ? "You Win" : "You Lose",Align.center,32,0));

            buttonPane.addActor(UITools.defaultTextButton("New Board", 1, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Change Color button pressed.");
                    ag.newBoard();
                }
            }));

            buttonPane.addActor(UITools.defaultTextButton("Exit Game", 2, new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // System.out.println("Exit button pressed.");
                    exit = true;
                    Main.game.setScreen(new MainMenu());
                }
            }));

            buttonPane.pad(0, 10, 0, 10);
            
            return UITools.putInVisableContainer(buttonPane, 620, 250, 0);
        }

    }
}
