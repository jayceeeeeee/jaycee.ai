package magnetization.tools;

import java.util.ArrayList;

/*
 * params for the magnetization of the subconsciousness on the present comparing
 */
public class ParamsInJava {
	
	private int el_max_charge; //ensemble_left.max_charge
	private int em_max_charge; //ensemble_middle.max_charge
	private ArrayList<Integer> em_charges; //ensemble_middle.charges
	private String txt; //txt of the path
	private String left_txt; //ensemble_left.txt
	private BoostWords boost_words; //here boost_words and aggregated_elements will be the same because we're magnetizing on the comparing
	private String element; //params.element
	
	public ParamsInJava() {
		
	}

	public String getTxt() {
		return txt;
	}

	public void setTxt(String txt) {
		this.txt = txt;
	}

	public String getLeft_txt() {
		return left_txt;
	}

	public void setLeft_txt(String left_txt) {
		this.left_txt = left_txt;
	}

	public BoostWords getBoost_words() {
		return boost_words;
	}

	public void setBoost_words(BoostWords boost_words) {
		this.boost_words = boost_words;
	}

	public String getElement() {
		return element;
	}

	public void setElement(String element) {
		this.element = element;
	}

	public int getEl_max_charge() {
		return el_max_charge;
	}

	public void setEl_max_charge(int el_max_charge) {
		this.el_max_charge = el_max_charge;
	}

	public int getEm_max_charge() {
		return em_max_charge;
	}

	public void setEm_max_charge(int em_max_charge) {
		this.em_max_charge = em_max_charge;
	}

	public ArrayList<Integer> getEm_charges() {
		return em_charges;
	}

	public void setEm_charges(ArrayList<Integer> em_charges) {
		this.em_charges = em_charges;
	}
	
}
