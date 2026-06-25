package com.game.penrose;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class Logger implements ApplicationLogger, Runnable {
    private final FileHandle logFile;
	private final List<Log> queue = Collections.synchronizedList(new LinkedList<>());
	private final Thread parentThread;

	protected class Log {
		protected String message;
		protected Throwable ex;

        public Log(Throwable ex, String message) {
            this.ex = ex;
            this.message = message;
        }
	}

    public Logger(String fileName, Thread parentThread) {
        logFile = Gdx.files.local(fileName); 
		logFile.writeString("", false);
		this.parentThread = parentThread;
    }

    @Override
	public void log (String tag, String message) {
        String m = "[INFO:: " + tag + "] " + message;
		queue.add(new Log(null, m));
	}

	@Override
	public void log (String tag, String message, Throwable exception) {
		String m = "[INFO:: " + tag + "] " + message;
		//System.out.println(m);
		queue.add(new Log(exception, m));
		//exception.printStackTrace(System.out);
	}

	@Override
	public void error (String tag, String message) {
		String m = "[ERROR:: " + tag + "] " + message;
		queue.add(new Log(null, m));
	}

	@Override
	public void error (String tag, String message, Throwable exception) {
		String m = "[ERROR:: " + tag + "] " + message;
		//System.out.println(m);
		queue.add(new Log(exception, m));
		exception.printStackTrace(System.err);
	}

	@Override
	public void debug (String tag, String message) {
		String m = "[DEBUG:: " + tag + "] " + message;
		//System.out.println(m);
		queue.add(new Log(null, m));
		//System.out.println("" + queue.size());
	}

	@Override
	public void debug (String tag, String message, Throwable exception) {
		String m = "[DEBUG:: " + tag + "] " + message;
		System.out.println(m);
		queue.add(new Log(exception, m));
		exception.printStackTrace(System.out);
	}

	@Override
    @SuppressWarnings({ "CallToPrintStackTrace", "null" })
	public void run() {
		System.out.println("starting logger");
		while (true) { 
			if(!queue.isEmpty()) {
				String message = queue.getFirst().message;
				Throwable ex = queue.getFirst().ex;
				queue.removeFirst();
				if (ex == null) {
					logFile.writeString(message + "\n", true);
					System.out.println(message);

				} else {
					logFile.writeString(message + "\n", true);
					try {
						ex.printStackTrace(new PrintWriter(logFile.file()));
					} catch (FileNotFoundException e) {
						e.printStackTrace();
					}
					System.out.println(message);
					ex.printStackTrace();
				}
			} else if(parentThread.getState() == Thread.State.TERMINATED){
				System.exit(200);
			}
		}
	}


    
}
