package db.structure;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import logs.Logs;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import main.Main;
import tools.ComputeImportance;

public class Element {

	/*
	 * basic properties
	 */
	@JsonProperty("txt")
	private String content;
	@JsonProperty("id")
	private int id = -1;
	@JsonProperty("position")
	private int position = -1;
	@JsonProperty("charges")
	private ArrayList<Charge> charges = null;
	/*
	 * advanced properties for reasoning
	 */
	@JsonProperty("list")
	private int list = -1;
	//id of the pointed element if there is
	@JsonProperty("element_pointed")
	private int element_pointed = -1;
	/*
	 * this variable is a duplicate basically since it is already contained in the element_pointed element
	 * but it will be quicker to find it directly here when we'll have to search for CLs which use families instead of element ids
	 */
	@JsonProperty("list_pointed")
	private int list_pointed = -1;
	/*
	 * this variable is only useful for creating implicits in defaultReflexion
	 * and we don't need it in db because CLs are based on families not ensembles
	 * and even if we need to know on which ensembles we are pointing in the comparing to create an implicit
	 * 	it will only happen on changes anyway, and not on equivalence in the future
	 * 	so even in this case we don't need to know the ensemble_pointed of the compared
	 * 
	 * which is perfect as an element can belong to multiple ensembles
	 * so it all makes sense
	 */
	@JsonIgnore
	private int ensemble_pointed = -1;
	/*
	 * 
	 */
	
	public Element() {
		
	}
	
	public Element(String content, int position) {
		this.content = content;
		this.position = position;
	}
	
	public Element(String content) {
		this.content = content;
	}

	public String getContent() {
		return content;
	}
	
	/*
	 * 
	 */

	public void magnetize(boolean strict) {
		Logs.log("Magnetizing element: "+content);
		//if nothing is magnetized yet
		if(!content.equals("") && this.element_pointed == -1 && this.list_pointed == -1) {
			Path path = Main.operations.magnetize(this, Magnetization.Type.ELEMENTS, strict, new BoostWords()).getPath();
			if(path != null) {
				path.init();
				double importance = 0.0;
				for(int i=0; i<path.getEm().size(); i++) {
					/*
					 * we only take fully corresponding elements
					 * or partially corresponding on the right if strict==false
					 * 
					 * the query will also avoid magnetizing on ourselves
					 */
					if(path.getEm().get(i).getContent().equals(content) || 
						(!strict && 
						path.getEm().get(i).getContent().length() > content.length() && 
						path.getEm().get(i).getContent().substring(0, content.length()).equals(content))) {
						//
						Logs.log("We found element i: "+i+", strict: "+strict+", content: "+path.getEm().get(i).getContent());
						//we take the most important element
						double importance_tmp = ComputeImportance.calculateAbsoluteImportance(path.getEm().get(i));
						if(importance_tmp > importance) {
							Logs.log("We choose it, element_pointed: "+path.getEm().get(i).getId());
							//we set the magnetized element
							this.element_pointed = path.getEm().get(i).getId();
							this.list_pointed = path.getEm().get(i).getList();
							this.ensemble_pointed  = path.getEm().getId();
							/*
							 * we have to update the content to of it wasn't a strict magnetization
							 * no need to update any other thing as if we're here that means
							 * we're in the comparing and on the present cursor (last element of comparing)
							 * (in ComparisonToEnsembles)
							 */
							if(!strict) this.content = path.getEm().get(i).getContent();
							//
							Logs.close_log();
						}
						Logs.close_log();
					}
				}
			}
			else {
				Logs.log("no path found");
				Logs.close_log();
			}
		}
		else {
			Logs.log("Element is empty or already magnetized:");
			Logs.close_log();
		}
		Logs.close_log();
	}
	
	/*
	 * link is meant for the pointed element
	 */
	@JsonIgnore
	public boolean isNewLink() {
		//no new link if no link at all
		if(element_pointed == -1) return false;
		//
		return Main.operations.isNewLink(id);
	}
	
	/*
	 * 
	 */
	
	public ArrayList<Integer> chargesToListIntegers(){
		if(charges == null) return null;
		ArrayList<Integer> chargesInt = new ArrayList<Integer>();
		for(Charge c : charges) {
			chargesInt.add(c.getId());
		}
		return chargesInt;
	}
	
	/*
	 * 
	 */
	
	public void setContent(String content) {
		this.content = content;
	}
	
	public int getPosition() {
		return position;
	}
	
	public void setPosition(int position) {
		this.position = position;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public ArrayList<Charge> getCharges() {
		return charges;
	}

	public void setCharges(ArrayList<Charge> charges) {
		this.charges = charges;
	}

	public String printCharges() {
		String r = "[";
		if(charges != null) {
			for(Charge c : charges) {
				r += c.getId()+", ";
			}
		}
		r += "]";
		return r;
	}

	public int getList() {
		return list;
	}

	public void setList(int list) {
		this.list = list;
	}

	public int getElement_pointed() {
		return element_pointed;
	}

	public void setElement_pointed(int element_pointed) {
		this.element_pointed = element_pointed;
	}

	public int getList_pointed() {
		return list_pointed;
	}

	public void setList_pointed(int list_pointed) {
		this.list_pointed = list_pointed;
	}

	public int getEnsemble_pointed() {
		return ensemble_pointed;
	}

	public void setEnsemble_pointed(int ensemble_pointed) {
		this.ensemble_pointed = ensemble_pointed;
	}
	
}
