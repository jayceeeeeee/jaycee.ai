package magnetization;

import java.util.Map.Entry;

import org.json.JSONObject;

import db.operations.JSONManipulation;
import db.structure.Element;
import db.structure.Path;
import db.structure.Path.PathResult;
import logs.Logs;
import magnetization.tools.BoostWords;
import magnetization.tools.MagnetizationOnPresent;
import main.Main;
import tools.ReadFile;

public class Magnetization {
	
	/*
	 * See here for origin, scale and decay parameters (we use exponential decay function)
	 * https://www.elastic.co/guide/en/elasticsearch/reference/current/query-dsl-function-score-query.html
	 * 
	 * equation: e^(-log(2)*(abs(x-origin)/500)*10)
	 */
	
	public static int origin = 0; //origin of decay function
	public static double scale = 500.0; //speed of decay
	public static double decay = 10.0; //value of decay function on x=scale
	//
	public static int limitX = 0; //number of charges from which we stop using the decay function and use a constant instead
	public static boolean noLimit = true; //if noLimit true then limit = origin so we use the decay function forever
	public static double limitY = 1.0E-46; //limit of double inside DB ES to avoid scores of 0 when too low
	public static int limitBoosters = Integer.MAX_VALUE; //limiting the number of boosters we use in order to reduce query complexity
	//
	private static String query_consciousness = ReadFile.fromFileToString("./queries/magnetization_consciousness.json");
	private static String query_elements = ReadFile.fromFileToString("./queries/magnetization_elements.json");
	private static String query_subconsciousness = ReadFile.fromFileToString("./queries/magnetization_subconsciousness.json");
	private static String script_consciousness = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/magnetization_consciousness.java");
	private static String script_subconsciousness = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/magnetization_subconsciousness.java");
	//type of magnetization
	public static enum Type {
	  CONSCIOUS,
	  SUBCONSCIOUS,
	  ELEMENTS
	}
	
	/*
	 * 
	 */

	/*
	 * here we calculate the boosts and before we cut the future also because we avoid to boost virtual elements
	 * the reason is that boosters are here for extension and extension only happens in the past
	 * even if boosting virtual elements can make a bit of sense it won't be worth it in term of precision 
	 * since it will mostly belong to the compared (it is basically a copy most of the time) and not the present
	 * which is not what we really want
	 */
	public static PathResult magnetize(Element element, Magnetization.Type type, boolean strict, BoostWords boost_words) {
		String content = element.getContent();
		//
		Logs.log("magnetization of: "+content+", boosters: "+boost_words.getBoost_string_clean());
		//we escape regex characters
		String element_escaped = content.replaceAll("[+\\-=&|><!(){}\\[\\]^\"~*?\\.$:\\\\/]", "\\\\$0").replaceAll("\\\\", "\\\\\\\\\\\\\\\\");
		/*
		 * we escape the paths we have already have tested in cache in java as they might differ in the db because of update latency
		 * in which case the score might differ too and then we might miss a better scoring path in db (because we only retrieve the highest score)
		 */
		String paths_escaped = escapePathsCache();
		//
		Logs.log("escaped string for regex in ES: "+content);
		Logs.close_log();
		//
		String processed_query;
		if(type == Type.CONSCIOUS) processed_query = query_consciousness
				.replaceAll("\\{\\{element_escaped\\}\\}", element_escaped)
				.replaceAll("\\{\\{paths_escaped\\}\\}", paths_escaped)
				.replaceAll("\\{\\{script\\}\\}", script_consciousness)
				.replaceAll("\\{\\{boost_words\\}\\}", boost_words.getBoost_string())
				.replaceAll("\\{\\{origin\\}\\}", ""+origin)
				.replaceAll("\\{\\{scale\\}\\}", ""+scale)
				.replaceAll("\\{\\{decay\\}\\}", ""+decay)
				.replaceAll("\\{\\{limitX\\}\\}", ""+limitX)
				.replaceAll("\\{\\{limitY\\}\\}", ""+limitY);
		else if(type == Type.ELEMENTS) processed_query = query_elements
				/*
				 * if the element is just before the future then that means its end is not determined 
				 * so that it's not a strict magnetization on its content
				 * so we process it differently by adding .* in the regex
				 */
				.replaceAll("\\{\\{element_escaped\\}\\}", element_escaped + ((strict) ? "" : ".*"))
				.replaceAll("\\{\\{paths_escaped\\}\\}", paths_escaped)
				.replaceAll("\\{\\{script\\}\\}", script_consciousness)
				.replaceAll("\\{\\{element_id\\}\\}", ""+element.getId())
				.replaceAll("\\{\\{boost_words\\}\\}", boost_words.getBoost_string())
				.replaceAll("\\{\\{origin\\}\\}", ""+origin)
				.replaceAll("\\{\\{scale\\}\\}", ""+scale)
				.replaceAll("\\{\\{decay\\}\\}", ""+decay)
				.replaceAll("\\{\\{limitX\\}\\}", ""+limitX)
				.replaceAll("\\{\\{limitY\\}\\}", ""+limitY);
		//else type is SUBCONSCIOUS
		else processed_query = query_subconsciousness
				.replaceAll("\\{\\{element_escaped\\}\\}", element_escaped)
				.replaceAll("\\{\\{paths_escaped\\}\\}", paths_escaped)
				.replaceAll("\\{\\{element\\}\\}", content)
				.replaceAll("\\{\\{script\\}\\}", script_subconsciousness)
				.replaceAll("\\{\\{boost_words\\}\\}", boost_words.getBoost_string())
				.replaceAll("\\{\\{boost_words_clean\\}\\}", boost_words.getBoost_string_clean())
				.replaceAll("\\{\\{origin\\}\\}", ""+origin)
				.replaceAll("\\{\\{scale\\}\\}", ""+scale)
				.replaceAll("\\{\\{decay\\}\\}", ""+decay)
				.replaceAll("\\{\\{limitX\\}\\}", ""+limitX)
				.replaceAll("\\{\\{limitY\\}\\}", ""+limitY);
		
		//we retrieve the path from the result in a json format
		JSONObject jo = Main.operations.getJSONFromResponse(Main.client.searchQuery(Main.indexPath, processed_query, 1));
		//we choose a path including potential result from magnetizing on the comparing in subconscious magnetization
		PathResult pathResult = choosePath(jo, type, element, boost_words);
		/*
		 * logs
		 */
		if(pathResult.getPath() == null) Logs.log("nothing has been found to magnetize");
		else Logs.log("path magnetized: "+pathResult.getPath().getTxt()+", id: "+pathResult.getPath().getId());
		Logs.close_log();
		Logs.log("Magnetization time took: "+JSONManipulation.extractTookValue(jo));
		Logs.close_log();
		Logs.close_log();
		//
		return pathResult;
	}

	private static PathResult choosePath(JSONObject jo, Magnetization.Type type, Element element, BoostWords boost_words) {
		Logs.log("choosing a path");
		//
		PathResult pathResult = null;
		boolean resultFound = (JSONManipulation.extractFirstResult(jo) != null);
		/*
		 * if we are on the first magnetization (subconscious one), then we add a query on the present comparing in java
		 * and test if it is better or not than the classic query on the past (whole bdd)
		 */
		if(resultFound && type == Magnetization.Type.SUBCONSCIOUS) {
			Logs.log("we have a result but we also test on the present comparing");
			//
			double score_in_es = JSONManipulation.extractScore(JSONManipulation.extractFirstResult(jo));
			/*
			 * we start the magnetization on the present comparing
			 */
			MagnetizationOnPresent magnetizationInJava = new MagnetizationOnPresent(element, boost_words);
			magnetizationInJava.start();
			double score_in_java = magnetizationInJava.getScore();
			/*
			 * we get the best scoring result out of this one and the one of the previous query
			 * and we choose the corresponding path
			 */
			if(Math.max(score_in_es, score_in_java) == score_in_java) {
				Logs.log("we choose the present");
				Logs.close_log();
				//
				pathResult = new PathResult(magnetizationInJava.getResultPath(), score_in_java);
			}
			else {
				Logs.log("we choose the result of the query");
				Logs.close_log();
				//we transform it to a path
				pathResult = new PathResult(JSONManipulation.fromJSONToPath(jo), score_in_es);
			}
			//
			Logs.close_log();
		}
		//else if the query returned 0 and we are on the first subconscious magnetization, then we only test with the present comparing
		else if(type == Magnetization.Type.SUBCONSCIOUS) {
			Logs.log("we have no result so we test the present now and choose it anyway");
			//
			MagnetizationOnPresent magnetizationInJava = new MagnetizationOnPresent(element, boost_words);
			magnetizationInJava.start();
			pathResult = new PathResult(magnetizationInJava.getResultPath(), magnetizationInJava.getScore());
			//
			Logs.close_log();
		}
		//else if we are in the normal case (matched a path in db and conscious magnetization) then we just transform the result to a path
		else if(resultFound) {
			Logs.log("we just have to choose the path from the query");
			//we transform it to a path
			pathResult = new PathResult(JSONManipulation.fromJSONToPath(jo), JSONManipulation.extractScore(JSONManipulation.extractFirstResult(jo)));
			//
			Logs.close_log();
		}
		//else if no result
		else {
			Logs.log("we have no result");
			Logs.close_log();
			//
			pathResult = new PathResult(null, 0.0);
		}
		//
		Logs.close_log();
		//
		return pathResult;
	}
	
	private static String escapePathsCache() {
		String result = "[";
		//
		//first boolean just to add the comma separator correctly
		boolean first = true;
		for(Entry<Integer, Path> entry : Main.operations.getOperationsInJava().getCachePath().entrySet()) {
			if(!first) result += ", ";
			int id = entry.getKey();
			result += ""+id;
			if(first) first = false;
		}
		//
		result += "]";
		return result;
	}

	/*
	 * the increment variable is useful for when we want to take into account the comparing and it is not registered yet
	 */
	public static void setOriginToMax(int increment) {
		origin = Main.operations.getMaxIdCharge()+increment;
		//
		if(noLimit) limitX = origin;
	}
	
}
