package com.game.penrose;

import java.util.LinkedList;
import java.util.Queue;

import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class Logger implements ApplicationLogger, Runnable{

    private final FileHandle logFile;
	private final Queue<String> queue = new LinkedList<>();

    public Logger(String fileName) {
        logFile = Gdx.files.local(fileName); 
    }

    @Override
	public void log (String tag, String message) {
        String m = "[INFO:: " + tag + "] " + message;
		queue.add(m);
	}

	@Override
	public void log (String tag, String message, Throwable exception) {
		String m = "[INFO:: " + tag + "] " + message;
		queue.add(m);
		exception.printStackTrace(System.out);
	}

	@Override
	public void error (String tag, String message) {
		String m = "[ERROR:: " + tag + "] " + message;
		queue.add(m);
	}

	@Override
	public void error (String tag, String message, Throwable exception) {
		String m = "[ERROR:: " + tag + "] " + message;
		queue.add(m);
		exception.printStackTrace(System.err);
	}

	@Override
	public void debug (String tag, String message) {
		String m = "[DEBUG:: " + tag + "] " + message;
		queue.add(m);
	}

	@Override
	public void debug (String tag, String message, Throwable exception) {
		System.out.println("[DEBUG:: " + tag + "] " + message);
		exception.printStackTrace(System.out);
	}

	@Override
	public void run() {
		while (true) { 
			if(!queue.isEmpty()) {
				String message = queue.poll();
				logFile.writeString(message + "\n", true);
				System.out.println(message);
			}
		}
	}


    
}
