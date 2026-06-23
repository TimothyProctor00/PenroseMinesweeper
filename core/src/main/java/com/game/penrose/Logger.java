package com.game.penrose;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class Logger implements ApplicationLogger, Runnable {
    private final FileHandle logFile;
	private final List<String> queue = Collections.synchronizedList(new LinkedList<>());

    public Logger(String fileName) {
        logFile = Gdx.files.local(fileName); 
		logFile.writeString("", false);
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
		//System.out.println(m);
		queue.add(m);
		//System.out.println("" + queue.size());
	}

	@Override
	public void debug (String tag, String message, Throwable exception) {
		String m = "[DEBUG:: " + tag + "] " + message;
		queue.add(m);
		exception.printStackTrace(System.out);
	}

	@Override
	public void run() {
		System.out.println("starting logger");
		while (true) { 
			if(!queue.isEmpty()) {
				String message = queue.getFirst();
				queue.removeFirst();
				logFile.writeString(message + "\n", true);
				System.out.println(message);
			}
		}
	}


    
}
