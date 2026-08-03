package com.game.penrose.controllers;

import java.util.ArrayList;

import com.game.penrose.color.ColorFunction;
import com.game.penrose.global.Helper;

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
            for (int i = 0; i < tickets; i++) {
                hat.add(item.newInstance());
            }
        }
    }

    @SuppressWarnings("unchecked")
    public T pull() {
        //int index = Math.round((float) Math.random() * hat.size()) - 1;
        //int index = Helper.randomIntBetween(0, hat.size());
        //if(index < 0) index = 0;
        T result = peek();
        hat.remove(result);
        return result;
    }

    public void clear() {
        hat.clear();
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        int index = Helper.randomIntBetween(0, hat.size() - 1);
        //if(index < 0) index = 0;
        T result = (T) hat.get(index);
        return result;
    }
}
