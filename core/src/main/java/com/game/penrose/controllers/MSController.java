package com.game.penrose.controllers;

import com.badlogic.gdx.math.Vector2;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;

/**
 * encapsulates minesweeper gameplay mechanics
 * 
 */
public class MSController {
    private TileSet board;
    
    public MSController(TileSet board) {
        board.minesweeperPrep(.20625f, board.findNeighbors()); // TODO prep should be done on first click to avoid player hitting mine on start
        this.board = board;
    }

    public void sweep(Vector2 pos) {
        var tile = board.findTileAtPoint(pos);
        if (tile == null) return;

        if (!tile.isActive()) return;
        if (tile.isMined()) return; //TODO

        tile.setActive(false);
        if (tile.getNearbyMines() == 0) cascade(tile);
    }

    private void cascade(Tile tile) {

    }

}
