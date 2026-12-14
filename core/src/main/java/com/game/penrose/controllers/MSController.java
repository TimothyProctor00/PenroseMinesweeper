package com.game.penrose.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.game.penrose.global.Constants;
import com.game.penrose.mesh.Tile;
import com.game.penrose.mesh.TileSet;
import com.game.penrose.ui.ActiveGameHUD;
import com.game.penrose.ui.ActiveGameHUD.HUDInfo;

/**
 * encapsulates minesweeper gameplay mechanics
 * 
 */
public class MSController {
    private TileSet board;
    private boolean gameStarted = false;
    // private long t1;
    private int mines = 0, flags = 0, correctFlags = 0;
    private final HUDInfo hudInfo;
    private final String TAG = this.getClass().getSimpleName();


    private abstract class EndEvent extends Throwable{
        private final long time = hudInfo.timer.getTime();
        
        public EndEvent() {
            hudInfo.timer.pause();
        }

        public long getTime() {
            return time;
        }

    }

    public class FailEvent extends EndEvent {
        private final Tile failTile;

        public FailEvent(Tile failTile) {
            this.failTile = failTile;
        }

        public Tile getTile() {
            return failTile;
        }
        
    }

    public class WinEvent extends EndEvent {
        
    }
    
    public MSController(TileSet board, ActiveGameHUD.HUDInfo hudInfo) {
        if (Constants.GEN_MINES_BEFORE_CLICK) {
            mines = board.minesweeperPrep(Constants.DEFAULT_MINE_CHANCE, board.findNeighbors()); 
            startGame();
        } else {
            board.minesweeperPrep(0, board.findNeighbors());
        }
        
        this.hudInfo = hudInfo;
        this.board = board;
    }

    public void sweep(Vector2 pos) throws FailEvent {
        sweep(board.findTileAtPoint(pos));
    }

    @SuppressWarnings("unused")
    public void sweep(Tile tile) throws FailEvent {
        //var tile = board.findTileAtPoint(pos);
        if (tile == null || tile.isFlagged() || tile.area() < Constants.MIN_MINEABLE_SIZE) return;

        if (!gameStarted && !Constants.GEN_MINES_BEFORE_CLICK) {
            var excludedList = tile.getNeighbors();
            excludedList.add(tile);
            mines = board.layMines(Constants.DEFAULT_MINE_CHANCE, excludedList.toArray(new Tile[excludedList.size()]));
            startGame();
        }

        if (!tile.isActive()){ 
            Gdx.app.debug(TAG, "area of tile: " + tile + " is " + tile.area());
            return;
        }
        if (tile.isMined()) throw new FailEvent(tile);

        tile.setActive(false);
        if (tile.getNearbyMines() == 0) cascade(tile);


    }

    private void cascade(Tile tile) throws FailEvent {
        for (Tile neighbor : tile.getNeighbors()) {
            sweep(neighbor);
        }
    }

    private void startGame() {
        // t1 = System.currentTimeMillis();
        gameStarted = true;
        hudInfo.gameStarted = true;
        hudInfo.mines = mines;
        hudInfo.timer.start();
    }

    public void flag(Vector2 pos) throws WinEvent {
        flag(board.findTileAtPoint(pos));
    }

    public void flag(Tile tile) throws WinEvent {
        if(tile == null || !tile.isActive()) return;
        if (tile.isFlagged()) {
            flags--;
            tile.setFlagged(false);
            if (tile.isMined()) {
                correctFlags--;
            }
            
        } else {
            flags++;
            tile.setFlagged(true);
            if (tile.isMined()) {
                correctFlags++;
                if (correctFlags == mines && correctFlags == flags) {
                    throw new WinEvent();
                }
            }
        }
        hudInfo.flags = flags;
    }

}
