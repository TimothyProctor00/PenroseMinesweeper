package com.game.penrose.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Circle;
import com.game.penrose.Main;
import com.game.penrose.controllers.PatternRandomizationController.LineGenerator;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Constants.Difficulty;
import com.game.penrose.mesh.TileGrid;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.mesh.TileSetTests;
import com.game.penrose.pattern_generation.PatternGenerator;
import com.game.penrose.screens.ActiveGame;

public class Loaders {

    public static abstract class ActiveGameLoader  extends LoadingTask<com.game.penrose.controllers.Loaders.ActiveGameLoader.result>{
        protected TileSet board;
        public ActiveGameLoader() {
            super();
        }

        public class result {
            public TileSet board;

            public result(TileSet board) {
                this.board = board;
            }
        } 

        //public abstract result getResult();
    }

    public static LoadGameDifficulty loadGameDifficulty(Difficulty difficulty) {
        return new LoadGameDifficulty(difficulty);
    }

    public static class LoadGameDifficulty extends ActiveGameLoader {
        private String TAG = LoadGameDifficulty.class.getSimpleName();
        private int[] constraints = new int[2];
        private PatternGenerator pg;
        private PatternRandomizationController prc;
        private Difficulty difficulty;
        

        public LoadGameDifficulty(Difficulty difficulty) {
            super();
            totalTasks = 4;
            loadState = new LoadState(totalTasks);
            this.difficulty = difficulty;

            switch (difficulty) {
                case easy:
                    constraints = Constants.EASY_CONSTRAINTS;
                    break;

                case medium:
                    constraints = Constants.MEDIUM_CONSTRAINTS;
                    break;

                case hard:
                    constraints = Constants.HARD_CONSTRAINTS;
                    break;
            
                default:
                    break;
            }

        }

        @Override
        @SuppressWarnings("UseSpecificCatch")
        public void run() {
            boolean retry;
            do { 
                retry = false;
                try { 
                    loadState.setProgress(1, "Generating grid");
                    
                    pg = new PatternGenerator(new Circle(0,0, 2000));
                    prc = new PatternRandomizationController();
                    
                    LineGenerator lg;
                    int i = 1;
                    boolean b = false;
                    do {
                        b = false;
                        lg = prc.getLineGenerator();
                        lg.addLines(pg, i);
                        if (!lg.genAlone() && i < 1) {
                            b = true;
                            i++;
                            continue;
                        }
                        
                        pg.colide();
                        i++;
                    } while (b || !pg.constrain(constraints[0], constraints[1]));
                    
                    loadState.setProgress(2, "Creating tiles from grid");
                    TileGrid tiles = null;
                    
                    tiles = pg.createTileSet(); 
                    
                    
                    if(TileSetTests.selfIntersect(tiles) /*|| TileSetTests.holesExist(tiles, pg)*/) {
                        retry = true;
                        continue;
                    }
                    
                    
                    loadState.setProgress(3, "Initializing board");
                    board = new TileSet(tiles);

                    if(TileSetTests.boundayMiscalc(board)) {
                        retry = true;
                        continue;
                    }
                    
                    loadState.setProgress(4, "Generating color pallete");
                    ColorRandomizationController crc = new ColorRandomizationController(Main.getColor());
                    crc.applyRandomPallette(board);

                } catch (Throwable ex) {
                    Gdx.app.error(TAG, ex.getMessage(), ex);
                    retry = true;
                }
            } while (retry);

            loadState.finished = true;
        }

        @Override
        public result getResult() {
            if(!loadState.finished) return null;
            return new result(board);
        }

        @Override
        public void nextScreen(Main game) {
            if(!loadState.finished) return;
            game.setScreen(new ActiveGame(game, board, difficulty));
            Main.setPalette(board.palette);
        }


        
    }
}
