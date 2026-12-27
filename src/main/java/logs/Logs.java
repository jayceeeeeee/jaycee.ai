package logs;

import java.io.FileWriter;
import java.io.IOException;

public abstract class Logs {

	private static int tabulations = 0;
	private static FileWriter file = null;
	private static boolean opened = false;
	
	public static void log(String log) {
		String tabulations_string = "";
		for(int i=0; i<tabulations; i++) {
			tabulations_string += "|\t";
		}
		System.out.println(tabulations_string+log);
		//
		if(opened) {
			try {
				file.write(tabulations_string+log+"\n");
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		//
		tabulations++;
	}

	public static void close_log() {
		tabulations--;
	}
	
	public static void open() {
		try {
			file = new FileWriter("logs/logs.txt");
			opened = true;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void close() {
		try {
			file.close();
			opened = false;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
}
