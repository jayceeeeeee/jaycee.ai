package db.structure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import main.Main;
import tools.CopyObjects;

public class Path {
	
	/*
	 * from db
	 */
	@JsonProperty("id")
	private int id;
	@JsonProperty("ensemble_left.id")
	private int elId = -1;
	@JsonProperty("ensemble_middle.id")
	private int emId = -1;
	@JsonProperty("txt")
	private String txt = "";
	@JsonProperty("ensemble_left.txt")
	private String elTxt = "";
	@JsonProperty("ensemble_middle.txt")
	private String emTxt = "";
	@JsonProperty("ensemble_left.aggregated_elements")
	private Map<String, List<Integer>> elAggregatedElmts;
	@JsonProperty("ensemble_middle.aggregated_elements")
	private Map<String, List<Integer>> emAggregatedElmts;
	@JsonProperty("ensemble_left.elements")
	private List<ElementPath> elElements;
	@JsonProperty("ensemble_middle.elements")
	private List<ElementPath> emElements;
	@JsonProperty("ensemble_middle.charges")
	private List<Integer> charges;
	@JsonProperty("ensemble_left.max_charge")
	private int elMaxCharge;
	@JsonProperty("ensemble_middle.max_charge")
	private int emMaxCharge;
	/*
	 * not from db
	 */
	@JsonIgnore
	private Ensemble el = null; //ensemble_left
	@JsonIgnore
	private Ensemble em = null; //ensemble_middle (main ensemble)
	
	public Path() {
		
	}
	
	public Path(Ensemble el, Ensemble em) {
		this.el = el;
		this.em = em;
		//
		if(el != null) {
			this.elId = el.getId();
			this.elTxt = el.getContent();
		}
		this.emId = em.getId();
		this.txt = ((el != null) ? el.getContent() : "")+em.getContent();
		this.emTxt = em.getContent();
		//aggregated elements init and elements also in the same looop and max_charge
		int max_charge_id = 0;
		emElements =  new ArrayList<ElementPath>();
		emAggregatedElmts = new HashMap<String, List<Integer>>();
		charges = new ArrayList<Integer>();
		//for em
		for(int i=0; i<em.size(); i++) {
			Element element = em.get(i);
			if(!element.getContent().equals("")) {
				//we initiate the key with a counter for the use of boosters in magnetization
				int counter_element = 1;
				while(emAggregatedElmts.containsKey(element.getContent()+"."+counter_element)) counter_element++;
				String key_aggregated_element = element.getContent()+"."+counter_element;
				//on ajoute toutes les charges sous forme de tableau
				ArrayList<Integer> aggregatedElmt = new ArrayList<Integer>();
				ArrayList<Charge> charges_element = element.getCharges();
				if(charges_element != null) {
					for(int j=0; j<charges_element.size(); j++) {
						int charge_id = charges_element.get(j).getId();
						if(max_charge_id < charge_id) max_charge_id = charge_id;
						aggregatedElmt.add(charge_id);
						charges.add(charge_id);
					}
				}
				//we add the aggregated element
				emAggregatedElmts.put(key_aggregated_element, aggregatedElmt);
				emElements.add(new ElementPath(element.getId(), element.getContent(), element.getPosition(), key_aggregated_element));
			}
		}
		this.emMaxCharge = max_charge_id;
		//for el (we process it after as we need keys of aggregated elements to follow order from right to left
		max_charge_id = 0;
		elElements =  new ArrayList<ElementPath>();
		elAggregatedElmts = new HashMap<String, List<Integer>>();
		if(el != null) {
			for(int i=0; i<el.size(); i++) {
				Element element = el.get(i);
				if(!element.getContent().equals("")) {
					//we initiate the key with a counter for the use of boosters in magnetization
					int counter_element = 1;
					/*
					 * here we use emAggregatedElmts because we continue the counters from em as that's how we'll do extension after
					 * (from em to el)
					 * and we need to not count two times same booster
					 */
					while(emAggregatedElmts.containsKey(element.getContent()+"."+counter_element) || 
							elAggregatedElmts.containsKey(element.getContent()+"."+counter_element)) counter_element++;
					String key_aggregated_element = element.getContent()+"."+counter_element;
					//on ajoute toutes les charges sous forme de tableau
					ArrayList<Integer> aggregatedElmt = new ArrayList<Integer>();
					ArrayList<Charge> charges_element = element.getCharges();
					if(charges_element != null) {
						for(int j=0; j<charges_element.size(); j++) {
							int charge_id = charges_element.get(j).getId();
							if(max_charge_id < charge_id) max_charge_id = charge_id;
							aggregatedElmt.add(charge_id);
						}
					}
					//we add the aggregated element
					elAggregatedElmts.put(key_aggregated_element, aggregatedElmt);
					elElements.add(new ElementPath(element.getId(), element.getContent(), element.getPosition(), key_aggregated_element));
				}
			}
		}
		this.elMaxCharge = max_charge_id;
	}
	
	/*
	 * we do a copy so that the initial path stays the same despite all the operations we will make later in this compared
	 * because we will need it at the end to register and compare and cut it at the right spots
	 * 
	 * we return a big and one ensemble with all the positions updated
	 */
	public Ensemble pathToEnsemble() {
		Ensemble ensemble = new Ensemble();
		Path pathCopy = CopyObjects.copyObjectPath(this);
		//
		int sizeEl = 0;
		int lengthEl = 0;
		//we add the el elements only if it exists
		//and we set up some variables for after
		if(pathCopy.getEl() != null) {
			ensemble.addAll(pathCopy.getEl());
			sizeEl = pathCopy.getEl().size();
			lengthEl = pathCopy.getElTxt().length();
		}
		ensemble.addAll(pathCopy.getEm());
		//we move the positions of em elements if there is an el
		if(pathCopy.getEl() != null) {
			//we change the positions of the elements accordingly
			for(int i=sizeEl; i<sizeEl+pathCopy.getEm().size(); i++) {
				ensemble.get(i).setPosition(lengthEl+ensemble.get(i).getPosition());
			}
		}
		ensemble.setContent(pathCopy.getElTxt()+pathCopy.getEmTxt());
		//
		return ensemble;
	}

	/*
	 * we transform the path into concrete ensembles (el+em+er)
	 * 
	 * also we test before if it is null or not because in the case of MagnetizationInJava on the comparing
	 * the path has already been initialized beforehand even if ids will be -1
	 */
	public void init() {
		if(el == null && elId != -1) el = Main.operations.getEnsemble(elId);
		//emId cannot be equal to -1 otherwise there is no path possible
		if(em == null) em = Main.operations.getEnsemble(emId);
	}

	public int getElId() {
		return elId;
	}

	public void setElId(int elId) {
		this.elId = elId;
	}

	public int getEmId() {
		return emId;
	}

	public void setEmId(int emId) {
		this.emId = emId;
	}

	public String getElTxt() {
		return elTxt;
	}

	public void setElTxt(String elTxt) {
		this.elTxt = elTxt;
	}

	public String getEmTxt() {
		return emTxt;
	}

	public void setEmTxt(String emTxt) {
		this.emTxt = emTxt;
	}

	public String getTxt() {
		return txt;
	}

	public void setTxt(String txt) {
		this.txt = txt;
	}

	public int getElMaxCharge() {
		return elMaxCharge;
	}

	public void setElMaxCharge(int elMaxCharge) {
		this.elMaxCharge = elMaxCharge;
	}

	public int getEmMaxCharge() {
		return emMaxCharge;
	}

	public void setEmMaxCharge(int emMaxCharge) {
		this.emMaxCharge = emMaxCharge;
	}

	public Ensemble getEl() {
		return el;
	}

	public void setEl(Ensemble el) {
		this.el = el;
		if(el != null) {
			this.elTxt = el.getContent();
			this.elId = el.getId();
		}
	}

	public Ensemble getEm() {
		return em;
	}

	public void setEm(Ensemble em) {
		this.em = em;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public List<Integer> getCharges() {
		return charges;
	}

	public void setCharges(List<Integer> charges) {
		this.charges = charges;
	}

	public Map<String, List<Integer>> getElAggregatedElmts() {
		return elAggregatedElmts;
	}

	public void setElAggregatedElmts(Map<String, List<Integer>> elAggregatedElmts) {
		this.elAggregatedElmts = elAggregatedElmts;
	}

	public Map<String, List<Integer>> getEmAggregatedElmts() {
		return emAggregatedElmts;
	}

	public void setEmAggregatedElmts(Map<String, List<Integer>> emAggregatedElmts) {
		this.emAggregatedElmts = emAggregatedElmts;
	}

	public List<ElementPath> getElElements() {
		return elElements;
	}

	public void setElElements(List<ElementPath> elElements) {
		this.elElements = elElements;
	}

	public List<ElementPath> getEmElements() {
		return emElements;
	}

	public void setEmElements(List<ElementPath> emElements) {
		this.emElements = emElements;
	}
	
	/*
	 * 
	 */
	
	public static class ElementPath {
		
		@JsonProperty("id")
		private int id;
		@JsonProperty("txt")
		private String content;
		@JsonProperty("position")
		private int position;
		@JsonProperty("key_aggregated")
		private String keyAggregated;
		
		public ElementPath() {
			
		}
		
		public ElementPath(int id, String content, int position, String keyAggregated) {
			this.id = id;
			this.content = content;
			this.position = position;
			this.keyAggregated = keyAggregated;
		}
		
		public int getId() {
			return id;
		}
		
		public void setId(int id) {
			this.id = id;
		}
		
		public String getContent() {
			return content;
		}
		
		public void setContent(String content) {
			this.content = content;
		}
		
		public String getKeyAggregated() {
			return keyAggregated;
		}
		
		public void setKeyAggregated(String keyAggregated) {
			this.keyAggregated = keyAggregated;
		}

		public int getPosition() {
			return position;
		}

		public void setPosition(int position) {
			this.position = position;
		}
		
	}
	
	/*
	 * 
	 */

	/*
	 * for magnetization result with score (useful for cache)
	 */
	public static class PathResult{
		
		private Path path;
		private double score;
		
		public PathResult(Path path, double score) {
			this.setPath(path);
			this.setScore(score);
		}

		public Path getPath() {
			return path;
		}

		public void setPath(Path path) {
			this.path = path;
		}

		public double getScore() {
			return score;
		}

		public void setScore(double score) {
			this.score = score;
		}
		
	}
	
}
