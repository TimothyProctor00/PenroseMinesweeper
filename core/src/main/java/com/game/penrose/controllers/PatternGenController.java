package com.game.penrose.controllers;

import com.game.penrose.pattern_generation.PatternGenerator;

public class PatternGenController {

    
    public interface LineGenerator {
        public abstract void addLines(PatternGenerator pg);
        public abstract boolean genAlone();
    }

    public interface RaffleItem {
        public abstract int getTickets();
    }

    
}
