package magnetization.tools;

import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONObject;

import consciousness.Comparing;
import consciousness.Consciousness;
import db.operations.JSONManipulation;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import magnetization.Magnetization;
import main.Main;
import tools.ReadFile;

public class BoostWords {
	
	/*
	 * for classic magnetization
	 */
	private String boost_string;
	private String boost_string_clean;
	/*
	 * for subconscious magnetization on the comparing in java
	 */
	private ArrayList<String> boost_array; //equivalent of boost_string
	private ArrayList<ArrayList<Integer>> boost_array_charges; //this will be the equivalent of aggregated_elements (array of array of charges)
	private ArrayList<String> boost_array_clean; //equivalent of boost_string_clean
	private ArrayList<Integer> boost_array_positions; //for getting the positions of the elements (we have it already in db but not here in java)
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		example1();
	}
	
	private static void example1() {
		JSONObject el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/boostwords_examples/example_1/ensembles/comparing_el.json"));
		JSONObject em_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/boostwords_examples/example_1/ensembles/comparing_em.json"));
		Ensemble el = JSONManipulation.fromJSONToEnsembleFake(el_jo);
		Ensemble em = JSONManipulation.fromJSONToEnsembleFake(em_jo);
		Main.consciousness = new Consciousness();
		Comparing ca = new Comparing(em);
		ca.setEl(el);
		ca.setPresentCursor(1);
		Main.consciousness.setComparing(ca);
		Main.init();
		//
		BoostWords bw = new BoostWords();
		//
		System.out.println(bw.boost_string);
		//
		Main.close();
	}
	
	/*
	 * 
	 */
	
	public BoostWords() {
		getBoosts();
		/*
		 * we set origin to max + and increment of the size of the present comparing (without future) 
		 * and we put * 2 as we have 2 charges per element
		 */
		Magnetization.setOriginToMax(this.getBoost_array().size()*2);
	}
	
	/*
	 * we return a copy of the list of elements to avoid any modification on the comparing
	 * and we cut the future by not adding anything after the present in that list
	 * 
	 * note that here the new element is not present yet because we add it after in add_unprediction()
	 * and if this is for the consciousness then boosts=null anyway
	 */
	private ArrayList<Element> cutFutureBoosts() {
		if(Main.consciousness != null && Main.consciousness.getComparing() != null) {
			int indicebeforeFuture = Main.consciousness.getComparing().getILastElementBeforeCursor();
			ArrayList<Element> boosts = new ArrayList<Element>();
			//we create a path to concatenate main_comparing and its el easily
			Path path_tmp = new Path(Main.consciousness.getComparing().getEl(), Main.consciousness.getComparing());
			Ensemble ensemble_path_comparing = path_tmp.pathToEnsemble();
			if(path_tmp.getEl() != null) indicebeforeFuture += path_tmp.getEl().size();
			//
			for(int i=0;i<=indicebeforeFuture;i++) {
				/*
				 * here we will have aggregated positions already unlike in the db because we use the path
				 * 
				 * we cut the element if overlapping on the present cursor
				 */
				String content_element = ensemble_path_comparing.get(i).getContent();
				int end_position_element = ensemble_path_comparing.get(i).getPosition()-((Main.consciousness.getComparing().getEl() != null) ? Main.consciousness.getComparing().getEl().getContent().length() : 0)+ensemble_path_comparing.get(i).getContent().length();
				if(end_position_element > Main.consciousness.getComparing().getPresentCursor()+1) {
					content_element = ensemble_path_comparing.get(i).getContent().substring(0, ensemble_path_comparing.get(i).getContent().length()-(end_position_element-(Main.consciousness.getComparing().getPresentCursor()+1)));
				}
				//we make a new element for boosters
				Element new_element = new Element(content_element, ensemble_path_comparing.get(i).getPosition());
				//if we have charges and we didn't cut the element
				if(ensemble_path_comparing.get(i).getCharges() != null && 
						content_element.equals(ensemble_path_comparing.get(i).getContent())) {
					//
					new_element.setCharges(ensemble_path_comparing.get(i).getCharges());
				}
				boosts.add(new_element);
			}
			return boosts;
		}
		else {
			return null;
		}
	}

	private void getBoosts() {
		ArrayList<Element> boosts = cutFutureBoosts();
		HashMap<String, Integer> boosts_counter = new HashMap<String, Integer>();
		boost_string = "[";
		boost_string_clean = "[";
		boost_array = new ArrayList<String>();
		boost_array_charges = new ArrayList<ArrayList<Integer>>();
		boost_array_clean = new ArrayList<String>();
		boost_array_positions = new ArrayList<Integer>();
		//
		if(boosts != null) {
			/*
			 * here we loop backward because extension in consciousness happens from future to past
			 * so it is more optimized to do it like this
			 * knowing moreover that boosters can be limited by limitBoosters to avoid too expensive computational costs
			 * 	so in that case it is vital to start from the right spot
			 */
			for (int i=boosts.size()-1; i>=0 && i>=boosts.size()-Magnetization.limitBoosters; i--) {
				//we don't add the empty elements
				if(!boosts.get(i).getContent().equals("")) {
					//we begin to count the number of occurences of this booster
					if(!boosts_counter.containsKey(boosts.get(i).getContent())) {
						boosts_counter.put(boosts.get(i).getContent(), 1);
					}
					//we increment it
					else {
						boosts_counter.put(boosts.get(i).getContent(), boosts_counter.get(boosts.get(i).getContent())+1);
					}
					//we add the booster in the string adding at the end the ".x" counter so the script will get it right
					boost_string += "\""+boosts.get(i).getContent()+"."+boosts_counter.get(boosts.get(i).getContent())+"\", ";
					boost_string_clean += "\""+boosts.get(i).getContent()+"\", ";
					boost_array.add(boosts.get(i).getContent()+"."+boosts_counter.get(boosts.get(i).getContent()));
					boost_array_charges.add((boosts.get(i).getCharges() == null) ? determineCharges(i) : boosts.get(i).chargesToListIntegers());
					boost_array_clean.add(boosts.get(i).getContent());
					boost_array_positions.add(boosts.get(i).getPosition());
				}
			}
		}
		//we verify that the string doesn't end with a comma
		if(boost_string.length() > 1 && boost_string.substring(boost_string.length()-2, boost_string.length()).equals(", ")) {
			boost_string = boost_string.substring(0, boost_string.length()-2);
			boost_string_clean = boost_string_clean.substring(0, boost_string_clean.length()-2);
		}
		//we close the array
		boost_string += "]";
		boost_string_clean += "]";
	}

	/*
	 * determine the charges that the elements of the comparing would have if registered
	 * note that we put two charges bcz it's real elements not virtual
	 */
	private ArrayList<Integer> determineCharges(int i) {
		ArrayList<Integer> charges = new ArrayList<Integer>();
		int max_id = Main.operations.getMaxIdCharge();
		charges.add(max_id+((i+1)*2)-1);
		charges.add(max_id+((i+1)*2));
		return charges;
	}

	public String getBoost_string() {
		return boost_string;
	}

	public void setBoost_string(String boost_string) {
		this.boost_string = boost_string;
	}

	public String getBoost_string_clean() {
		return boost_string_clean;
	}

	public void setBoost_string_clean(String boost_string_clean) {
		this.boost_string_clean = boost_string_clean;
	}

	public ArrayList<String> getBoost_array() {
		return boost_array;
	}

	public void setBoost_array(ArrayList<String> boost_array) {
		this.boost_array = boost_array;
	}

	public ArrayList<String> getBoost_array_clean() {
		return boost_array_clean;
	}

	public void setBoost_array_clean(ArrayList<String> boost_array_clean) {
		this.boost_array_clean = boost_array_clean;
	}

	public ArrayList<ArrayList<Integer>> getBoost_array_charges() {
		return boost_array_charges;
	}

	public void setBoost_array_charges(ArrayList<ArrayList<Integer>> boost_array_charges) {
		this.boost_array_charges = boost_array_charges;
	}

	public ArrayList<Integer> getBoost_array_positions() {
		return boost_array_positions;
	}

	public void setBoost_array_positions(ArrayList<Integer> boost_array_positions) {
		this.boost_array_positions = boost_array_positions;
	}
	
}
