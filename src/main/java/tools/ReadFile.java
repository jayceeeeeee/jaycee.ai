package tools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public abstract class ReadFile {

	public static String fromFileToString(String path) {
		String file = "";
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF-8"))) {
            String line;
            do {
                line = reader.readLine();
                if(line != null) file += line.replaceAll("\t", "");
            } while (line != null);
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
		return file;
	}

	public static String fromScriptToString(String path) {
		String file = "";
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF-8"))) {
            String line;
            boolean begin = false;
            boolean end = false;
            do {
                line = reader.readLine();
                if(line != null) {
                	if(!begin && line.contains("{{START}}")) begin = true;
                	else if (!end && line.contains("{{STOP}}")) end = true;
                	else if(begin && !end) file += line.replaceAll("\t", "");
                }
            } while (line != null);
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
		return file;
	}
	
	public static void changeTextInFileBetween(String path, String change, String start_trigger, String end_trigger) {
        // Step 1: Read the contents of the file
        StringBuilder contents = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF-8"))) {
            String line;
            boolean begin = false;
            boolean end = false;
            boolean changed = false;
            do {
                line = reader.readLine();
                if(line != null) {
                	if(!begin && line.contains(start_trigger)) {
                		contents.append(line).append("\n");
                		begin = true;
                	}
                	else if (!end && line.contains(end_trigger)) {
                		contents.append(line).append("\n");
                		end = true;
                	}
                	else if(begin && !end && !changed) {
                		contents.append(change).append("\n");
                		changed = true;
                	}
                	else if(!begin || end) {
                		contents.append(line).append("\n");
                	}
                }
            } while (line != null);
            reader.close();
            // Step 2: Open the file for writing
            BufferedWriter writer = new BufferedWriter(new FileWriter(path));
            // Step 5: Write the modified contents to the file
            writer.write(contents.toString());
            // Step 6: Close the file
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
}
