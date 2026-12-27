package tools.scriptspainless;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.json.JSONObject;

import consciousness.Comparing;
import consciousness.Consciousness;
import db.operations.JSONManipulation;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import db.structure.Path.ElementPath;
import exceptions.BoostWordWithNoNumberException;
import logs.Logs;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import magnetization.tools.MagnetizationOnPresent;
import magnetization.tools.ParamsInJava;
import main.Main;
import reflexion.Emotions;
import tools.ReadFile;

public abstract class magnetization_subconsciousness {
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		example3();
	}
	
	private static void example3() {
		//System.out.println(Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((74 - Magnetization.origin) / Magnetization.scale) * Magnetization.decay)));
		Main.init();
		Path path = Main.operations.getPathFromEmId(15);
		ParamsInJava doc = new ParamsInJava();
		BoostWords bw = new BoostWords();
		ArrayList<String> bw_ba = new ArrayList<String>();
		bw_ba.add("+.1");
		bw_ba.add("1.1");
		bw_ba.add(">.1");
		bw_ba.add("3.1");
		ArrayList<String> bw_bac = new ArrayList<String>();
		bw_bac.add("+");
		bw_bac.add("1");
		bw_bac.add(">");
		bw_bac.add("3");
		bw.setBoost_array(bw_ba);
		bw.setBoost_array_clean(bw_bac);
		doc.setBoost_words(bw);
		doc.setEl_max_charge(path.getElMaxCharge());
		doc.setElement("2");
		doc.setEm_charges(new ArrayList<Integer>(path.getCharges()));
		doc.setEm_max_charge(path.getEmMaxCharge());
		doc.setLeft_txt(path.getElTxt());
		doc.setTxt(path.getTxt());
		Magnetization.origin = 67;
		System.out.println("path, id: "+path.getId());
		System.out.println("score: "+calculate(path, doc));
		Main.close();
	}
	
	@SuppressWarnings("unused")
	private static void example2() {
		//init
		Logs.open();
		Magnetization.noLimit = false;
		Magnetization.limitX = 0;
		Magnetization.origin = 100;
		Magnetization.limitY = 0.01;
		Magnetization.limitBoosters = 100;
		Emotions.emotionalThreshold = 100;
		//
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/magnetization_examples/ensembles/comparing.json"));
		JSONObject comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/magnetization_examples/ensembles/comparing_el.json"));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		Ensemble comparing_el = JSONManipulation.fromJSONToEnsembleFake(comparing_el_jo);
		comparing.setEl(comparing_el);
		comparing.setPresentCursor(comparing.getContent().length()-1);
		Main.consciousness = new Consciousness();
		Main.consciousness.setComparing(comparing);
		BoostWords bw = new BoostWords();
		System.out.println(bw.getBoost_string());
		MagnetizationOnPresent mij = new MagnetizationOnPresent(new Element("5", -1), bw);
		mij.start();
		System.out.println(mij.getScore());
		//
		Logs.close();
	}
	
	@SuppressWarnings("unused")
	private static void example1() {
		//init db
		Main.init();
		//register
		JSONObject path_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/magnetization_examples/paths/path_1.json"));
		Main.client.indexDocJson(Main.indexPath, path_1_jo);
		//
		Main.close();
	}
	
	/*
	 * 
	 */
	
	/*
	 * this one is when we magnetize in java but not on present (it's different when it comes to the extension process)
	 */
	public static double calculate(Path path, ParamsInJava doc) {
		Logs.log("calculating in java now");
		//the score we return
		double score = 0;
		//if the max charge of the doc is beyond the limit then we can simplify the computations by flattening the importance of everything to a limit value we set beforehand
		boolean filtered = (doc.getEm_max_charge() <= Magnetization.origin-Magnetization.limitX);
		//the start of the extension from the current element (only useful in first subconscious magnetization)
		String extension = doc.getElement();
		//the best match of the extension we'll have
	    int best_match = -1;
		//while the extension works
		boolean matched_extension = true;
		//if filtered we flatten everything anyway so we just add all the charges with same value
		if(filtered) score = doc.getEm_charges().size()*Magnetization.limitY; 
		//else we use the decay equation
		else { 
			for (int id : doc.getEm_charges()) {
				score += Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
			}
		}
		int i=0;
		//the index at which the extension has stopped in the array of boosters
	    int i_max_extension = -1;
		//we loop on the boosters
		for (String boost_word : doc.getBoost_words().getBoost_array()){
			/*
			 * we check if the extension works at each loop 
			 * since the boosters are in the right order from right to left 
			 * 	beginning from the element we're searching
			 */
			if(matched_extension){
				//we extend here
	            String extension_tmp = doc.getBoost_words().getBoost_array_clean().get(i) + extension;
				//we use the indexof function to make sure the extension is present at least one character inside em and not fully into eg which is not what we want
				int pos_match = doc.getTxt().indexOf(extension_tmp, doc.getLeft_txt().length()+1-extension_tmp.length());
				matched_extension = (pos_match != -1);
				//if matched we update the variables useful for later extension calculation of importance
				if(matched_extension) {
	            	i_max_extension++;
	                extension = extension_tmp;
	                best_match = pos_match;
				}
			}
			//we search if there is an aggregated_element corresponding to the booster
			ArrayList<Integer> agg_element = null;
			for(Entry<String, List<Integer>> entry : path.getEmAggregatedElmts().entrySet()) {
				if(boost_word.equals(entry.getKey())) {
					agg_element = new ArrayList<Integer>(entry.getValue());
				}
			}
			//if we found one then we have to add its importance
			if(agg_element != null) {
				if(filtered) score += agg_element.size() * Magnetization.limitY; 
				else {
					for(int id : agg_element) {
						score += Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
					}
				}
	        }
	        i++;
	    }
		//we init the position of the booster to the end of the extension - element of course
		int position_booster = best_match+extension.length()-doc.getElement().length();
		//we use this indice to avoid looping on same elements for no reason at each booster
	    int k_last_element = 0;
	    //boolean to stop if we reached the end of all the elements of the path
	    boolean finish_extension = false;
	    for(int j=0; j<i_max_extension+1 && !finish_extension; j++) {
	    	//we remove length of the booster to know where it is positioned in the path
	        position_booster -= doc.getBoost_words().getBoost_array_clean().get(j).length();
	        //boolean to know that we can stop loop or not when we went above the position already
	        boolean finish_loop = false;
	        //we loop on all the elements of the path in reverse
	        for(int k=path.getEmElements().size()+path.getElElements().size()-1-k_last_element; k>=0 && !finish_loop; k--) {
	        	//we init some variables about the element corresponding to the booster if there is one
				int position_element;
				String txt_element;
				ArrayList<Integer> agg_element;
				//to know whether we are in em or not, because if in em then we already booster one time the corresponding element but not if in el
				boolean em = true;
				//if we already used this booster in the previous part or not
				boolean already_boosted = false;
				//key of aggregated element
				String key_aggregated;
				//if we are in em
	            if(k>=path.getElElements().size()) {
	            	//we calculate the indice of the element in em
	                int k_tmp = k-path.getElElements().size();
	                //we get the element in em and all its properties
	                ElementPath element = path.getEmElements().get(k_tmp);
	                position_element = doc.getLeft_txt().length()+element.getPosition();
	                txt_element = element.getContent();
	                key_aggregated = element.getKeyAggregated();
	                agg_element = new ArrayList<Integer>(path.getEmAggregatedElmts().get(key_aggregated));
	            }
	            //else if we're in el
	            else {
	                em = false;
	                //we get the element in em and all its properties
	                ElementPath element = path.getElElements().get(k);
	                position_element = element.getPosition();
	                txt_element = element.getContent();
	                key_aggregated = element.getKeyAggregated();
	                agg_element = new ArrayList<Integer>(path.getElAggregatedElmts().get(key_aggregated));
	                //we re-evaluate the filtered boolean
	                filtered = (doc.getEl_max_charge() <= Magnetization.origin-Magnetization.limitX);
	            }
	            //if it corresponds in the path
	            if(position_element == position_booster && doc.getBoost_words().getBoost_array_clean().get(j).equals(txt_element)) {
	            	//if in em then it is already boosted, or if in el but not same aggregated_key then already boosted too
	            	if(!key_aggregated.equals(doc.getBoost_words().getBoost_array().get(j)) || em) already_boosted = true;
	            	//we calculate the score again, adding more depending if it has already been boosted or not and if it's a new element from el or not
	                if(filtered) score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * agg_element.size() * Magnetization.limitY;
	                else {
	                    for (int id : agg_element){
	                        score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
	                    }
	                }
	                finish_loop = true;
	                k_last_element = k-1;
	            }
	            //else if it doesn't correspond but we already are above the position then we add minimal importance because it still has been extended so we count it and finish the loop
	            else if(position_element+txt_element.length() <= position_booster) {
	                score += Magnetization.limitY;
	                finish_loop = true;
	                k_last_element = k;
	            }
	        }
	        //if the loop has not been set to finished that means we finished the extension without a corresponding element in last pos so we add minimal importance too
	        if(!finish_loop) {
	            score += Magnetization.limitY;
	            finish_extension = true;
	        }
	    }
	    //
	    Logs.close_log();
	    //we return the score
	    return score;
	}
	
	
	
	/*
	 * for magnetization on present only
	 * 
	 * note that here we cannot have the array of boosters of size 0
	 */
	public static double calculate(ParamsInJava doc) {
		Logs.log("calculating in java now");
		//the score we return
		double score = 0;
		//if the max charge of the doc is beyond the limit then we can simplify the computations by flattening the importance of everything to a limit value we set beforehand
		boolean filtered = (doc.getEm_max_charge() <= Magnetization.origin-Magnetization.limitX);
		//the start of the extension from the current element (only useful in first subconscious magnetization)
		String extension = doc.getElement();
		//the best match of the extension we'll have
	    int best_match = -1;
		//while the extension works
		boolean matched_extension = true;
		//if filtered we flatten everything anyway so we just add all the charges with same value
		if(filtered) score = doc.getEm_charges().size()*Magnetization.limitY; 
		//else we use the decay equation
		else { 
			for (int id : doc.getEm_charges()) score += Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay)); 
		}
		int i=0;
		//the index at which the extension has stopped in the array of boosters
	    int i_max_extension = -1;
		//we loop on the boosters
		for (String boost_word : doc.getBoost_words().getBoost_array()){
			/*
			 * we check if the extension works at each loop 
			 * since the boosters are in the right order from right to left 
			 * 	beginning from the element we're searching
			 */
			if(matched_extension){
				//we extend here
	            String extension_tmp = doc.getBoost_words().getBoost_array_clean().get(i) + extension;
				//we use the indexof function to make sure the extension is present at least one character inside em and not fully into eg which is not what we want
				int pos_match = doc.getTxt().indexOf(extension_tmp, doc.getLeft_txt().length()+1-extension_tmp.length());
				matched_extension = (pos_match != -1);
				//if matched we update the variables useful for later extension calculation of importance
				if(matched_extension) {
					Logs.log("last extension matched: "+extension_tmp);
					Logs.close_log();
	            	i_max_extension++;
	                extension = extension_tmp;
	                best_match = pos_match;
				}
			}
			/*
			 * here we increment the end of the boost_word in order to avoid boosters boosting themselves, 
			 * 	so they only boost if they have a duplicate
			 * 	so we also have to get the position in the list of this incremented boost if existing
			 * also here boost_words and aggregated_elements are one and a same variable basically
			 * 	since we magnetize on the comparing itself
			 */
			String element_to_boost = boostWordIncrement(boost_word);
			int indice_element_to_boost = getIndiceContainingString(doc.getBoost_words().getBoost_array(), element_to_boost);
			//if we found one
			if(indice_element_to_boost != -1){
				Logs.log("we boost element_incremented: "+element_to_boost);
				Logs.close_log();
				//if filtered we simplify like said before
				if(filtered) score += (1 + (matched_extension ? 1 : 0)) * doc.getBoost_words().getBoost_array_charges().get(indice_element_to_boost).size() * Magnetization.limitY; 
				//else we apply the equation again
				else {
					for(int id : doc.getBoost_words().getBoost_array_charges().get(indice_element_to_boost)) {
						score += (1 + (matched_extension ? 1 : 0)) * Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
					}
				}
			}
			//
			i++;
		}
		//we init the position of the booster to the end of the extension - element of course
		int position_booster = best_match+extension.length()-doc.getElement().length();
		//we use this indice to avoid looping on same elements for no reason at each booster
	    int k_last_element = 0;
	    //boolean to stop if we reached the end of all the elements of the path
	    boolean finish_extension = false;
	    //el size from path, we use el_size and not em_size because main.comparing can have empty elements that we don't want to count
	    int el_size = ((Main.consciousness.getComparing().getEl() == null) ? 0 : Main.consciousness.getComparing().getEl().size());
	    //for each extended booster and while we didn't finish extending
	    for(int j=0; j<i_max_extension+1 && !finish_extension; j++) {
	    	//we remove length of the booster to know where it is positioned in the path
	        position_booster -= doc.getBoost_words().getBoost_array_clean().get(j).length();
	        //boolean to know that we can stop loop or not when we went above the position already
	        boolean finish_loop = false;
	        /*
	         * we loop on the elements from the path
	         * here it's not like in the query bcz in boost words, elements are already reversed
	         * so no need to re reverse it
	         */
	        for(int k=0+k_last_element; k<doc.getBoost_words().getBoost_array_clean().size() && !finish_loop; k++) {
	        	//boolean to know if we're on em or not, just for filtered and adding charge
	            boolean em = true;
	            //boolean to avoid boosting something we boosted already in the em even if we count the extension if it works
	            boolean already_boosted = false;
	            //if we are in el
	            if(k>=doc.getBoost_words().getBoost_array_clean().size()-el_size) {
	                em = false;
	                //we set up a new filtered for el because max_charge can differ
	                filtered = (doc.getEl_max_charge() <= Magnetization.origin-Magnetization.limitX);
	            }
	            //if the element corresponds to the extended booster
	            if(doc.getBoost_words().getBoost_array_positions().get(k) == position_booster && 
	            		doc.getBoost_words().getBoost_array_clean().get(j).equals(doc.getBoost_words().getBoost_array_clean().get(k))) {
	            	//
					Logs.log("the element corresponds: "+doc.getBoost_words().getBoost_array_clean().get(j)+", position: "+position_booster);
	            	/*
	            	 * if aggregated_keys are not the same or if we're still in em 
	            	 * then that means we already counted this booster in em previously so we don't do it twice
	            	 * 
	            	 * for that we increment the booster like said before because we don't boost elements on themselves
	            	 * and we also check it's different from non incremented booster so we avoid the 2 cases
	            	 */
	    			String element_to_boost = boostWordIncrement(doc.getBoost_words().getBoost_array().get(j));
	                if((!doc.getBoost_words().getBoost_array().get(k).equals(doc.getBoost_words().getBoost_array().get(j)) && 
	                	!doc.getBoost_words().getBoost_array().get(k).equals(element_to_boost))
	                	|| em) already_boosted = true;
	                //
	                Logs.log("already_boosted: "+already_boosted+", in_em: "+em);
	                Logs.close_log();
	                /*
	                 * calculate the importance
	                 * we do:
	                 * 	+1 if in el as it is new element then
	                 * 	+1 if it is a booster not already boosted
	                 * 	+1 because it corresponds to the extended booster
	                 * that's why there are all those ternary conditions
	                 */
	                if(filtered) score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * doc.getBoost_words().getBoost_array_charges().get(k).size()*Magnetization.limitY;
	                else {
	                    for (int id : doc.getBoost_words().getBoost_array_charges().get(k)){
	                        score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
	                    }
	                }
	                //if it corresponds then we finished loop for this booster
	                finish_loop = true;
	                k_last_element = k+1;
	                //
					Logs.close_log();
	            }
	            /*
	             * if it doesn't correspond and we already went after the position of the booster
	             * then we just add importance for the fact that it is an extended booster but nothing more
	             */
	            else if(doc.getBoost_words().getBoost_array_positions().get(k)+doc.getBoost_words().getBoost_array_clean().get(k).length() <= position_booster) {
	                Logs.log("nothing corresponds");
	                Logs.close_log();
	                //
	                score += Magnetization.limitY;
	                finish_loop = true;
	                k_last_element = k;
	            }
	        }
	        /*
	         * if we didn't set finish loop
	         * then that means this is the end of the path already
	         * so we add importance as above and terminate the main loop
	         */
	        if(!finish_loop) {
	        	Logs.log("nothing corresponded and this is the end");
                Logs.close_log();
                //
	            score += Magnetization.limitY;
	            finish_extension = true;
	        }
	    }
		//
		Logs.close_log();
		//we return the final score
		return score;
	}
	
	private static String boostWordIncrement(String boost_word) {
		// Find the last dot in the string
	    int lastDotIndex = boost_word.lastIndexOf(".");
        // If there's no dot in the string, we throw an exception
	    if (lastDotIndex == -1) boostWordWithNoNumberException();
	    // Split the string into two parts: the prefix and the number
	    String prefix = boost_word.substring(0, lastDotIndex + 1);
	    int number = Integer.parseInt(boost_word.substring(lastDotIndex + 1));
	    // Increment the number by 1
	    number++;
	    // Combine the prefix and the new number to form the new string
	    return prefix + Integer.toString(number);
	}

	private static void boostWordWithNoNumberException() {
		try {
			throw new BoostWordWithNoNumberException();
		}
		catch (BoostWordWithNoNumberException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private static int getIndiceContainingString(ArrayList<String> list, String target) {
	    for (int i = 0; i < list.size(); i++) {
	        String element = list.get(i);
	        if (element.equals(target)) {
	            return i;
	        }
	    }
	    // If the target string is not found in any element, return -1 to indicate failure
	    return -1;
	}
	
	/* DO NOT DELETE THIS COMMENT PART - IT IS USED IN THE JSON QUERIES THROUGH A READFILE *
	//{{START}}
	double score = 0;
    boolean filtered = (doc['ensemble_middle.max_charge'][0] <= params.origin-params.limitX);
    String extension = params.element;
    boolean matched_extension = true;
    int best_match = -1;
    if(filtered) score = doc['ensemble_middle.charges'].size()*params.limitY;
    else {
        for (id in doc['ensemble_middle.charges']) score += Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((id - params.origin) / params.scale) * params.decay));
    }
    int i=0;
    int i_max_extension = -1;
    for (boost_word in params.boost_words){
        if(matched_extension){
            String extension_tmp = params.boost_words_clean[i] + extension;
            int pos_match = doc['txt.keyword'].value.indexOf(extension_tmp, doc['ensemble_left.txt.keyword'].value.length()+1-extension_tmp.length());
            matched_extension = (pos_match != -1);
            if(matched_extension) {
            	i_max_extension++;
                extension = extension_tmp;
                best_match = pos_match;
            }
        }
        if(doc['ensemble_middle.aggregated_elements.'+boost_word].size() > 0){
            if(filtered) score += doc['ensemble_middle.aggregated_elements.'+boost_word].size()*params.limitY;
            else {
                for (id in doc['ensemble_middle.aggregated_elements.'+boost_word]){
                    score += Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((Integer.parseInt(id) - params.origin) / params.scale) * params.decay));
                }
            }
        }
        i++;
    }
    long position_booster = best_match+extension.length()-params.element.length();
    int k_last_element = 0;
    boolean finish_extension = false;
    for(int j=0; j<i_max_extension+1 && !finish_extension; j++) {
        position_booster -= params.boost_words_clean[j].length();
        boolean finish_loop = false;
        for(int k=doc['ensemble_middle.elements.id'].size()+doc['ensemble_left.elements.id'].size()-1-k_last_element; k>=0 && !finish_loop; k--) {
            long position_element;
            String txt_element;
            def agg_element;
            boolean em = true;
            boolean already_boosted = false;
            String key_aggregated;
            if(k>=doc['ensemble_left.elements.id'].size()) {
                int k_tmp = k-doc['ensemble_left.elements.id'].size();
                def element = params._source['ensemble_middle.elements'][k_tmp];
                position_element = doc['ensemble_left.txt.keyword'].value.length()+element['position'];
                txt_element = element['txt'];
                key_aggregated = element['key_aggregated'];
                agg_element = doc['ensemble_middle.aggregated_elements.'+key_aggregated];
            }
            else {
                em = false;
                def element = params._source['ensemble_left.elements'][k];
                position_element = element['position'];
                txt_element = element['txt'];
                key_aggregated = element['key_aggregated'];
                agg_element = doc['ensemble_left.aggregated_elements.'+key_aggregated];
                filtered = (doc['ensemble_left.max_charge'][0] <= params.origin-params.limitX);
            }
            if(position_element == position_booster && params.boost_words_clean[j] == txt_element) {
                if(key_aggregated != params.boost_words[j] || em) already_boosted = true;
                if(filtered) score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * agg_element.size()*params.limitY;
                else {
                    for (id in agg_element){
                        score += (1 + ((already_boosted) ? 0 : 1) + ((em) ? 0 : 1)) * Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((Integer.parseInt(id) - params.origin) / params.scale) * params.decay));
                    }
                }
                finish_loop = true;
                k_last_element = k-1;
            }
            else if(position_element+txt_element.length() <= position_booster) {
                score += params.limitY;
                finish_loop = true;
                k_last_element = k;
            }
        }
        if(!finish_loop) {
            score += params.limitY;
            finish_extension = true;
        }
    }
    return score;
	//{{STOP}}
	*/

}