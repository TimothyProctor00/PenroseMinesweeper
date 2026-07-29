package com.game.penrose.controllers;

import java.util.HashMap;
import java.util.Map;

import com.game.penrose.Main;

public abstract class LoadingTask<T> implements Runnable {
    
    protected int totalTasks = 0;
    public LoadState loadState;
    //public Map<String, Object> loadResult = new HashMap<>();

    public class LoadState {
        public String currentTask;
        public final int totalTasks;
        public int currentTaskNum;
        public boolean finished = false;

        public LoadState(int totalTasks) {
            this.totalTasks = totalTasks;
        }

        public void setProgress(int taskNumber, String taskString) {
            currentTask = taskString;
            currentTaskNum = taskNumber;
        }

    }

    // public LoadingTask(int totalTasks) {
    //     this.loadState = new LoadState(totalTasks);
    // }

    public abstract T getResult();
    
    public abstract void nextScreen(Main game);

    // @Override
    // public void run() {

    // }
    
}
