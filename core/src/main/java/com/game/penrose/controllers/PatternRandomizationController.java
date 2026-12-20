package com.game.penrose.controllers;

import com.game.penrose.controllers.Raffle.RaffleItem;
import com.game.penrose.global.Helper;
import com.game.penrose.pattern_generation.PatternGenerator;

public class PatternRandomizationController {
    private final Raffle<LineGenerator> raffle = new Raffle<>();

    public PatternRandomizationController() {
        raffle.add(new LineRow());
        raffle.add(new LineGrid());
    }

    public LineGenerator getLineGenerator() {
        return raffle.pull();
    }

    public static interface LineGenerator extends RaffleItem {
        public abstract void addLines(PatternGenerator pg, int number);
        public abstract boolean genAlone();
    }

    public class LineRow implements LineGenerator{
        private float angle = Helper.randomFloatBetween(0, 180);
        private float offset = 50;
        private float shift = Helper.randomFloatBetween(0, 180);
        private float disorder = 0; //Helper.randomFloatBetween(0, offset/2);
        private int amount = Helper.randomIntBetween(1, 15);

        @Override
        public int getTickets() {
            return 5;
        }

        @Override
        public LineRow newInstance() {
            return new LineRow();
        }

        @Override
        public void addLines(PatternGenerator pg, int number) {
            if(number < 2) {
                angle = 0;
            }
            pg.addLineRow(angle, offset, shift, disorder, amount);
        }

        @Override
        public boolean genAlone() {
            return false;
        }
    
    }

    public class LineGrid implements LineGenerator {
        private float angle = Helper.randomFloatBetween(0, 180);
        private float offset = 50;
        private float disorder = 0; 
        // private float disorder = Helper.randomFloatBetween(0, offset/2);
        private int amount = Helper.randomIntBetween(1, 15);
        private int folds = Helper.randomIntBetween(2, 11);

        @Override
        public int getTickets() {
            return 5;
        }

        @Override
        public LineGrid newInstance() {
            return new LineGrid();
        }

        @Override
        public void addLines(PatternGenerator pg, int number) {
            if(number < 2) {
                angle = 0;
            }
            pg.addLineGrid(folds, angle, offset, disorder, amount);
        }

        @Override
        public boolean genAlone() {
            return true;
        }
    }

    

    



}
