package db.structure;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;

import db.operations.JSONManipulation;
import exceptions.EmptyEnsembleException;
import logs.Logs;
import main.Main;

public class Ensemble extends ArrayList<Element> {

	private static final long serialVersionUID = 1L;
	/*
	 * we ignore those properties as it bugs with objectmapper since we extend arraylist so we have to do it manually
	 */
	@JsonIgnore
	protected String content;
	@JsonIgnore
	protected int id = -1;
	
	public Ensemble() {
		
	}
	
	public Ensemble(String content) {
		setContent(content);
		this.add(new Element(content, 0));
	}
	
	public Ensemble(Ensemble ensemble) {
		this.content = ensemble.content;
		this.id = ensemble.id;
		for(Element e : ensemble) {
			this.add(e);
		}
	}

	public Ensemble findEl() {
		Path path = Main.operations.getPathFromEmId(this.id);
		if(path != null && path.getElId() != -1) {
			return Main.operations.getEnsemble(path.getElId());
		}
		else return null;
	}
	
	public void actualize_content() {
		content = "";
		for(int i=0; i<this.size(); i++) {
			content += this.get(i).getContent();
		}
	}
	
	public void actualize_positions() {
		for(int i=0; i<this.size(); i++) {
			if(i==0) this.get(i).setPosition(0);
			else this.get(i).setPosition(this.get(i-1).getPosition()+this.get(i-1).getContent().length());
		}
	}

	/*
	 * not that here it is normally impossible to have id_el = -1 if not first ensemble of the db
	 * because this function is only used in the registered function and we always have the el registered before 
	 * or at least with an id_el already decided and set up, so in that case if we have a new el not existing yet
	 * 	that means the em is new anyway, otherwise we wouldn't have done any el in the first place
	 */
	public boolean isNew(int id_el) {
		emptyEnsembleException();
		//
		boolean is_new = false;
		//we query
		Path path = Main.operations.isNewEnsemble(id_el, content, getAggregatedElements());
		is_new = (path == null);
		//we update the id of the ensemble then
		if(!is_new) {
			id = path.getEmId();
			//
			Logs.log("ensemble is not new so we copy it: id: "+id);
			Logs.close_log();
			/*
			 * we also update the elements
			 * but if we just made a new magentizatino on this element then we have to keep it
			 */
			Ensemble result = Main.operations.getEnsemble(id);
			//
			Logs.log("this ensemble: "+JSONManipulation.fromEnsembleToJSON(this));
			Logs.close_log();
			Logs.log("ensembleFromDB (or cache): "+JSONManipulation.fromEnsembleToJSON(result));
			Logs.close_log();
			//
			for(int i=0; i<result.size(); i++) {
				int tmp_element_pointed = this.get(i).getElement_pointed();
				int tmp_list_pointed = this.get(i).getList_pointed();
				int tmp_ensemble_pointed = this.get(i).getEnsemble_pointed();
				//actualizing the element
				this.set(i, result.get(i));
				//keeping the new links
				if(tmp_element_pointed != -1) {
					this.get(i).setElement_pointed(tmp_element_pointed);
					this.get(i).setList_pointed(tmp_list_pointed);
					this.get(i).setEnsemble_pointed(tmp_ensemble_pointed);
				}
			}
		}
		else id = -1;
		//
		return is_new;
	}
	
	public String getAggregatedElements() {
		String result = "[";
		//we create the concatenated strings
		for(int i=0; i<this.size(); i++) {
			if(!this.get(i).getContent().equals("")) result += "\""+getAggregatedElement(i)+"\", ";
		}
		//we end the strings
		if(result.length()>1) result = result.substring(0, result.length()-2);
		//
		result += "]";
		//
		return result;
	}

	public String getAggregatedElement(int i) {
		int counter = 1;
		for(int j=0; j<i; j++) {
			if(this.get(j).getContent().equals(this.get(i).getContent())) counter++;
		}
		return this.get(i).getContent()+"."+counter;
	}
	
	private void emptyEnsembleException() {
		try {
			if(this.size() == 0) throw new EmptyEnsembleException();
		}
		catch(EmptyEnsembleException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	//print the logs of the ensemble
	public String get_logs_elements() {
		// Print the differences
        String affichage = "";        
        for (int i=0; i<this.size(); i++) {
        	affichage += "-" + this.get(i).getPosition()+ "-" + this.get(i).getContent();
        }
        return affichage;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}
	
}
