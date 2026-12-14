package com.game.penrose.global;

public abstract class Constants {
    public final static float MIN_MINEABLE_SIZE = 2150;
    public final static float DEFAULT_MINE_CHANCE = .20625f;
    public final static boolean GEN_MINES_BEFORE_CLICK = false;
    public final static boolean PRECISE_COLL_CALCULATIONS = true;

    public enum Difficulty {easy, medium, hard;}
    public final static int[] EASY_CONSTRAINTS = {150, 300};
    public final static int[] MEDIUM_CONSTRAINTS = {450, 700};
    public final static int[] HARD_CONSTRAINTS = {900, 1100};
}
