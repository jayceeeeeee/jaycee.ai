package main;
import java.io.IOException;

import consciousness.Consciousness;
import db.cache.OperationsInJava;
import db.operations.Client;
import db.operations.Operations;
import logs.Logs;
import magnetization.Magnetization;
import reflexion.Emotions;
import tools.ReadFile;

/**
 * 
 */

/**
 * @author jaube
 *
 */
public class Main {

	/**
	 * @param args
	 */

	public static Consciousness consciousness = null; //consciousness
	public static Client client = null; //db client
	public static Operations operations = null;
	public static String indexPath = null; //name of index path
	public static String indexEnsemble = null; //name of index ensemble
	public static String indexCL = null; //name of indec cl
	public static String indexList = null; //name of indec list
	public static int i_char_input = -1;
	public static String input = "";
	
	/*
	 * 
	 */
	
	public static void main(String[] args) {
		//input = "Je m'appelle Cedric. Je m'appelle , je suis un indien qui fait d ela meditation h24 et que personne m'embette, allo alot";
		input = "je suis, ";
		init();
		processInput();
		close();
	}
	
	public static void processInput() {
		for(i_char_input = 0; i_char_input < input.length(); i_char_input++){
			String character = Character.toString(input.charAt(i_char_input));
			//if predicted
			if(predicted(character)) {
				Logs.log("predicted: "+character);
				//we move forward in time
				consciousness.move_forward();
				//
				Logs.close_log();
			}
			//if unpredicted
			else {
				Logs.log("unpredicted: "+character);
				/* if we're here that means that
				 * either we're already in an ensemble but the next input doesn't correspond
				 * or that we just created a new thread of consciousness
				 * so in any case we have to launch a new comparison
				 * and add the character to the consciousness
				*/
				add_unprediction(character);
				//we can move forward in time now
				consciousness.move_forward();
				//we launch a new comparison
				consciousness.refresh();
				//
				Logs.close_log();
			}
			//logs
			consciousness.log();
		}
	}

	/*
	 * 
	 */
	
	public static void init() {
		boolean testing_mode = false;
		//
		Logs.open();
		String postfix_indexes = "";
		if(testing_mode) postfix_indexes = "_massive";
		//input = "My name is Cedric. My name is ";
		indexPath = "jaycee_path"+postfix_indexes;
		indexEnsemble = "jaycee_ensemble"+postfix_indexes;
		indexCL = "jaycee_cl"+postfix_indexes;
		indexList = "jaycee_list"+postfix_indexes;
		client = new Client();
		client.createClient("user", "userpwd");
		if(!testing_mode) deleteAndcreateIndexes();
		operations = new Operations();
		Magnetization.noLimit = false;
		Magnetization.limitX = 1000000;
		Magnetization.limitY = 0.01;
		Magnetization.limitBoosters = 100;
		Emotions.emotionalThreshold = 100;
		//we deactivate the cache for now as we don't have enough computing resources anyway
		OperationsInJava.activate_cache = false;
		//
		Logs.log("init done.");
		Logs.close_log();
	}
	
	public static void deleteAndcreateIndexes() {
		/*
		 * here we can choose to delete the index to reinit jaycee completely or not
		 */
		client.deleteIndex(indexPath);
		client.deleteIndex(indexEnsemble);
		client.deleteIndex(indexCL);
		client.deleteIndex(indexList);
		//
		String mapping_path = ReadFile.fromFileToString("./mappings/path.json");
		String mapping_ensemble = ReadFile.fromFileToString("./mappings/ensemble.json");
		String mapping_CL = ReadFile.fromFileToString("./mappings/cl.json");
		String mapping_list = ReadFile.fromFileToString("./mappings/list.json");
		client.createIndex(indexPath, mapping_path);
		client.createIndex(indexEnsemble, mapping_ensemble);
		client.createIndex(indexCL, mapping_CL);
		client.createIndex(indexList, mapping_list);
		refresh_client();
	}
	
	public static void close() {
		Logs.close();
		//
		try {
			client.getClient()._transport().close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	//comparing is not empty && we got a prediction && next input is corresponding
	private static boolean predicted(String character) {
		return !empty()
				&& consciousness.getComparing().getContent().length() > consciousness.getComparing().getPresentCursor()+1
				&& character.equals(Character.toString(consciousness.getComparing().getContent().charAt(consciousness.getComparing().getPresentCursor()+1)));
	}
	
	//if consciousness is empty
	private static boolean empty() {
		return consciousness == null ;
	}
	
	/*
	 * note that the management of threads (subconscious vs conscious one), 
	 * implying a prioritization or not happens inside the consciousness class 
	 * (after this function call)
	 */
	private static void add_unprediction(String character) {
		//if consciousness is empty we launch a new one based on the current character
		if(empty()) {
			consciousness = new Consciousness(character);
		}
		else {
			consciousness.add_unprediction(character);
		}
	}
	
	public static void refresh_client() {
		client.refresh(indexPath);
		client.refresh(indexEnsemble);
		client.refresh(indexCL);
		client.refresh(indexList);
	}

}
