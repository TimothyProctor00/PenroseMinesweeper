package com.game.penrose.controllers;

import com.badlogic.gdx.math.Vector2;
import com.game.penrose.global.Constants;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;

/**
 * encapsulates minesweeper gameplay mechanics
 * 
 */
public class MSController {
    private TileSet board;
    private boolean gameStarted = false;
    private long t1;
    private int mines = 0;
    
    public MSController(TileSet board) {
        if (Constants.GEN_MINES_BEFORE_CLICK) {
            mines = board.minesweeperPrep(Constants.DEFAULT_MINE_CHANCE, board.findNeighbors()); 
            startGame();
        } else {
            board.minesweeperPrep(0, board.findNeighbors());
        }
        
        this.board = board;
    }

    @SuppressWarnings("unused")
    public void sweep(Vector2 pos) {
        var tile = board.findTileAtPoint(pos);
        if (tile == null) return;

        if (!gameStarted && !Constants.GEN_MINES_BEFORE_CLICK) {
            mines = board.layMines(0, tile);
            startGame();
        }

        if (!tile.isActive()) return;
        if (tile.isMined()) return; //TODO

        tile.setActive(false);
        if (tile.getNearbyMines() == 0) cascade(tile);
    }

    private void cascade(Tile tile) {

    }

    private void startGame() {
        t1 = System.currentTimeMillis();
        gameStarted = true;
    }

}
