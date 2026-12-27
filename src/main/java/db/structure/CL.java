package db.structure;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CL {
	
	@JsonProperty("id")
	private int id = -1;
	@JsonProperty("list_cause")
	private int list_cause = -1;
	@JsonProperty("list_consequence")
	private int list_consequence = -1;
	/*
	 * ratio is a string because it is a function not a simple number 
	 * (combination of simple numbers ordered in various additions and multiplications parts basically
	 * depending on the process used by various implicits and explicts)
	 * 
	 * this will be this variable that determines if two CLs are same or not
	 * (if the family_cause and family_consequence are same of course)
	 * and if so then instead of duplicating the CL we'll just add charge to the CL
	 * works like for elements basically
	 * and this is what will determine it's "probability" (based on magnetization so) of happening 
	 * and therefore of being chosen by the reasoning algorithm
	 */
	@JsonProperty("ratio")
	private String ratio;
	@JsonProperty("charges")
	private ArrayList<Charge> charges = null;
	@JsonProperty("max_charge")
	private int maxCharge;
	/*
	 * 
	 */
	
	public CL() {
		
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getList_cause() {
		return list_cause;
	}

	public void setList_cause(int list_cause) {
		this.list_cause = list_cause;
	}

	public int getList_consequence() {
		return list_consequence;
	}

	public void setList_consequence(int list_consequence) {
		this.list_consequence = list_consequence;
	}

	public String getRatio() {
		return ratio;
	}

	public void setRatio(String ratio) {
		this.ratio = ratio;
	}

	public ArrayList<Charge> getCharges() {
		return charges;
	}

	public void setCharges(ArrayList<Charge> charges) {
		this.charges = charges;
	}

	public int getMaxCharge() {
		return maxCharge;
	}

	public void setMaxCharge(int maxCharge) {
		this.maxCharge = maxCharge;
	}
	
	/*
	 * 
	 */
	
	public String toString() {
		String s = "";
		s += "id: "+id+", family_cause: "+list_cause+", family_consequence: "+list_consequence+", ratio: "+ratio;
		return s;
	}
	
}
