package com.game.penrose.controllers;

import com.game.penrose.Main;
import com.game.penrose.global.Constants;
import com.game.penrose.global.Constants.Difficulty;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.screens.ActiveGame;

public class Loaders {

    public abstract class ActiveGameLoader  extends LoadingTask<com.game.penrose.controllers.Loaders.ActiveGameLoader.result>{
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
        return (new Loaders()).new LoadGameDifficulty(difficulty);
    }

    public class LoadGameDifficulty extends ActiveGameLoader {
        private int[] constraints = new int[2];
        

        public LoadGameDifficulty(Difficulty difficulty) {
            super();
            totalTasks = 10;
            loadState = new LoadState(totalTasks);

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
        public void run() {
            loadState.setProgress(1, "");
            
            
        }

        @Override
        public result getResult() {
            if(!loadState.finished) return null;
            return new result(board);
        }

        @Override
        public void nextScreen(Main game) {
            if(!loadState.finished) return;
            game.setScreen(new ActiveGame(game, board));
        }
        
    }
}
