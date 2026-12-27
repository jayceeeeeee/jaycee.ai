package magnetization.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import db.structure.Path.ElementPath;
import logs.Logs;
import main.Main;
import tools.CopyObjects;
import tools.scriptspainless.magnetization_subconsciousness;

public class MagnetizationOnPresent extends MagnetizationInJava {
	
	public MagnetizationOnPresent(Element element, BoostWords boost_words) {
		super(element, boost_words);
	}

	/*
	 * 
	 */

	public void start() {
		/*
		 * execute the equivalent of the regexp query
		 * just checking if we match the element in the comparing (excluding the future)
		 */
		String emTxt = Main.consciousness.getComparing().getPresentContent();
		//
		Logs.log("we start a magnetization in java of: "+element.getContent()+", in: "+emTxt);
		//
		if(emTxt.contains(element.getContent())) {
			Logs.log("we found it");
			/*
			 * create the parameters of the variable doc[] that will contain all the information we need in a Path for the query
			 * this is here that we should cut the exceptions (future)
			 */
			params = createParams();
			//execute the magnetization script in java and compute the score to return
			score = magnetization_subconsciousness.calculate(params);
			//the result path to return
			transformToAPath();
			//
			Logs.close_log();
		}
		//else we let path to null
		//
		Logs.close_log();
	}
	
	private ParamsInJava createParams() {
		Logs.log("we create params...");
		//
		ParamsInJava params = new ParamsInJava();
		int i_beginning_em = (Main.consciousness.getComparing().getEl() == null) ? 0 : Main.consciousness.getComparing().getEl().size();
		//
		params.setBoost_words(boost_words);
		if(i_beginning_em != 0) {
			ArrayList<Integer> last_charges_el = boost_words.getBoost_array_charges().get(boost_words.getBoost_array_charges().size()-i_beginning_em);
			params.setEl_max_charge(last_charges_el.get(last_charges_el.size()-1));
		}
		else params.setEl_max_charge(0);
		//
		ArrayList<Integer> last_charges_em = boost_words.getBoost_array_charges().get(0);
		params.setEm_max_charge(last_charges_em.get(last_charges_em.size()-1));
		//
		ArrayList<Integer> charges = new ArrayList<Integer>();
		for(int i=0; i<boost_words.getBoost_array_charges().size()-i_beginning_em; i++) {
			for(int j=0; j<boost_words.getBoost_array_charges().get(i).size(); j++) {
				charges.add(boost_words.getBoost_array_charges().get(i).get(j));
			}
		}
		params.setEm_charges(charges);
		//note that here the comparing will always be Main.comparing since this is the one we pass for the boosters
		params.setTxt(((Main.consciousness.getComparing().getEl() == null) ? "" : Main.consciousness.getComparing().getEl().getContent())+Main.consciousness.getComparing().getPresentContent());
		params.setElement(element.getContent());
		params.setLeft_txt((Main.consciousness.getComparing().getEl() != null) ? Main.consciousness.getComparing().getEl().getContent() : "");
		//
		Logs.close_log();
		//
		return params;
	}

	private void transformToAPath() {
		Logs.log("we transform the result into a path");
		//
		Ensemble elInit = Main.consciousness.getComparing().getEl();
		resultPath = new Path();
		resultPath.setId(-1);
		resultPath.setEl((elInit != null) ? CopyObjects.copyArrayListEnsemble(elInit) : null);
		resultPath.setElId((elInit != null) ? elInit.getId() : -1);
		resultPath.setEmId(-1);
		Ensemble copy_comparing = CopyObjects.copyArrayListEnsemble(Main.consciousness.getComparing());
		//we remove empty element in the pathinit
		for(int i=0; i<copy_comparing.size(); i++) {
			if(copy_comparing.get(i).getContent().equals("")) {
				copy_comparing.remove(i);
				i--;
			}
		}
		resultPath.setEm(copy_comparing);
		resultPath.setTxt(((elInit != null) ? resultPath.getEl().getContent() : "")+resultPath.getEm().getContent());
		resultPath.setElTxt((elInit != null) ? resultPath.getEl().getContent() : "");
		resultPath.setEmTxt(resultPath.getEm().getContent());
		resultPath.setEmMaxCharge(params.getEm_max_charge());
		resultPath.setElMaxCharge(params.getEl_max_charge());
		/*
		 * we can do that because if we're here that means we're in a subconscious magnetization
		 * so the bosst arrays doesn't have a future so it is the same array as if we took aggregated elements
		 * 
		 * also we don't care about those three variables because it will be replaced by a newly registered path 
		 * if we prioritize it in Register() in UpdateConsciousness
		 * so all those variables are set only for coherence purpose, and we don't care if we don't have the correct ids or charges yet
		 * because we don't use it anyway
		 */
		Map<String, List<Integer>> emAggregatedElmts = new HashMap<String, List<Integer>>();
		ArrayList<ElementPath> emElements = new ArrayList<ElementPath>();
		int i_beginning_em = (Main.consciousness.getComparing().getEl() == null) ? 0 : Main.consciousness.getComparing().getEl().size();
		for (int i=boost_words.getBoost_array().size()-i_beginning_em-1; i>=0; i--) {
			emAggregatedElmts.put(boost_words.getBoost_array().get(i), boost_words.getBoost_array_charges().get(i));
			emElements.add(new ElementPath(-1, boost_words.getBoost_array_clean().get(i), boost_words.getBoost_array_positions().get(i), boost_words.getBoost_array().get(i)));
		}
		resultPath.setEmAggregatedElmts(emAggregatedElmts);
		resultPath.setEmElements(emElements);
		if(i_beginning_em != 0) {
			Map<String, List<Integer>> elAggregatedElmts = new HashMap<String, List<Integer>>();
			ArrayList<ElementPath> elElements = new ArrayList<ElementPath>();
			for (int i=boost_words.getBoost_array().size()-1; i>=boost_words.getBoost_array().size()-i_beginning_em; i--) {
				elAggregatedElmts.put(boost_words.getBoost_array().get(i), boost_words.getBoost_array_charges().get(i));
				elElements.add(new ElementPath(-1, boost_words.getBoost_array_clean().get(i), boost_words.getBoost_array_positions().get(i), boost_words.getBoost_array().get(i)));
			}
			resultPath.setElAggregatedElmts(elAggregatedElmts);
			resultPath.setElElements(elElements);
		}
		resultPath.setCharges(params.getEm_charges());
		//
		Logs.close_log();
	}
	
}
