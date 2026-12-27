package tools.scriptspainless;

import java.util.ArrayList;
import java.util.Map.Entry;

import db.structure.Path;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import magnetization.tools.ParamsInJava;
import main.Main;

public abstract class magnetization_consciousness {
	
	public static void main(String[] args) {
		example1();
	}
	
	private static void example1() {
		Main.init();
		Path path = Main.operations.getPathFromEmId(22);
		ParamsInJava doc = new ParamsInJava();
		BoostWords bw = new BoostWords();
		ArrayList<String> bw_ba = new ArrayList<String>();
		bw_ba.add(">.1");
		bw_ba.add("3.1");
		bw_ba.add("=.1");
		bw_ba.add("2.1");
		bw_ba.add("+.1");
		bw_ba.add("1.1");
		ArrayList<String> bw_bac = new ArrayList<String>();
		bw_bac.add(">");
		bw_bac.add("3");
		bw_bac.add("=");
		bw_bac.add("2");
		bw_bac.add("+");
		bw_bac.add("1");
		bw.setBoost_array(bw_ba);
		bw.setBoost_array_clean(bw_bac);
		doc.setBoost_words(bw);
		doc.setEl_max_charge(path.getElMaxCharge());
		doc.setElement(">");
		doc.setEm_charges(new ArrayList<Integer>(path.getCharges()));
		doc.setEm_max_charge(path.getEmMaxCharge());
		doc.setLeft_txt(path.getElTxt());
		doc.setTxt(path.getTxt());
		Magnetization.origin = 93;
		System.out.println("path, id: "+path.getId());
		System.out.println("score: "+calculate(path, doc));
		Main.close();
	}

	/*
	 * not that here we cannot have the array of boosters of size 0
	 */
	public static double calculate(Path path, ParamsInJava doc) {
		//the score we return
		double score = 0.0;
		//if the max charge of the doc is beyond the limit then we can simplify the computations by flattening the importance of everything to a limit value we set beforehand
		boolean filtered = (doc.getEm_max_charge() <= Magnetization.origin-Magnetization.limitX);
		//if filtered we flatten everything anyway so we just add all the charges with same value
		if(filtered) score = doc.getEm_charges().size()*Magnetization.limitY; 
		//else we use the decay equation
		else { 
			for (int id : doc.getEm_charges()) score += Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay)); 
		}
		//we loop on the boosters
		for (int i=0; i<doc.getBoost_words().getBoost_array().size(); i++){
			String boost_word = doc.getBoost_words().getBoost_array().get(i);
			//we check if we have this aggregated_element in the path corresponding to the above boost_word
			for(Entry<String, java.util.List<Integer>> entry : path.getEmAggregatedElmts().entrySet()) {
				String agg_element = entry.getKey();
				//if we found it
				if(boost_word.equals(agg_element)) {
					//if filtered
					if(filtered) score += entry.getValue().size() * Magnetization.limitY; 
					//else we apply the equation again
					else {
						for(int id : entry.getValue()) {
							score += Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
						}
					}
					//no need to continue the loop if we found it
					break;
				}
			}
		}
		//returning the score
		return score;
		
		/* DO NOT DELETE THIS COMMENT SECTION, IT IS USED BY QUERIES IN ES
		//{{START}}
		double score = 0;
		boolean filtered = (doc['ensemble_middle.max_charge'][0] <= params.origin-params.limitX);
		if(filtered) score = doc['ensemble_middle.charges'].size()*params.limitY; 
		else { 
			for (id in doc['ensemble_middle.charges']) score += Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((id - params.origin) / params.scale) * params.decay)); 
		}
		for (boost_word in params.boost_words){
			if(doc['ensemble_middle.aggregated_elements.'+boost_word].size() > 0){
				if(filtered) score += doc['ensemble_middle.aggregated_elements.'+boost_word].size()*params.limitY; 
				else { 
					for (id in doc['ensemble_middle.aggregated_elements.'+boost_word]){
						score += Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((Integer.parseInt(id) - params.origin) / params.scale) * params.decay));
					}
				}
			}
		}
		return score;
		//{{STOP}}
		*/
	}
	
}