package com.game.penrose.controllers;

import java.util.ArrayList;

import com.game.penrose.color.ColorFunction;

public class Raffle<T extends com.game.penrose.controllers.Raffle.RaffleItem> {
    private ArrayList<RaffleItem> hat = new ArrayList<>();
    
    public static interface RaffleItem {
        public abstract int getTickets();
        public abstract RaffleItem newInstance();
    }


    public void add(T item) {
        int tickets = item.getTickets();

        if(tickets <= 0) return;
        if(tickets == 1) hat.add(item);
        else {
            for (int i = 1; i < hat.size(); i++) {
                hat.add(item.newInstance());
            }
        }
    }

    @SuppressWarnings("unchecked")
    public T pull() {
        int index = Math.round((float) Math.random() * hat.size()) - 1;
        if(index < 0) index = 0;
        T result = (T) hat.get(index);
        hat.remove(index);
        return result;
    }

    public void clear() {
        hat.clear();
    }

    public T peek() {
        int index = Math.round((float) Math.random() * hat.size()) - 1;
        if(index < 0) index = 0;
        T result = (T) hat.get(index);
        return result;
    }
}
