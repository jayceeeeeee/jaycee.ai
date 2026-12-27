package register.tools;

import java.util.ArrayList;

import org.json.JSONObject;

import consciousness.Comparing;
import db.operations.JSONManipulation;
import db.structure.CL;
import db.structure.Charge;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import logs.Logs;
import main.Main;
import reflexion.Emotions;
import reflexion.tools.CauseConsequence;
import register.Register;
import tools.CopyObjects;

public class BulkRegister {

	Register register;
	/*
	 * for ease of use
	 */
	Comparing comparing;
	/*
	 * buffer variables to avoid refreshing too much
	 */
	private int max_id_ensemble = Main.operations.getMaxIdEnsemble()+1;
	private int max_id_path = Main.operations.getMaxIdPath()+1;
	private int max_id_element = Main.operations.getMaxIdElement()+1;
	private int max_id_charge = Main.operations.getMaxIdCharge()+1;
	private int max_id_cl = Main.operations.getMaxIdCL()+1;
	private int max_id_list = Main.operations.getMaxIdList()+1;
	private ArrayList<UpdateChargeElement> chargesToUpdateElements = new ArrayList<UpdateChargeElement>();
	private ArrayList<UpdateChargeCL> chargesToUpdateCLs = new ArrayList<UpdateChargeCL>();
	private ArrayList<UpdateElementList> elementsToUpdateLists = new ArrayList<UpdateElementList>();
	private ArrayList<Element> linksToUpdateElements = new ArrayList<Element>(); //for updating links (elements pointed) of the elements
	/*
	 * lists of objects to register for each index
	 * we will also put them in the Cache system
	 */
	private ArrayList<Ensemble> ensemblesToRegister = new ArrayList<Ensemble>();
	private ArrayList<Path> pathsToRegister = new ArrayList<Path>();
	private ArrayList<List> listsToRegister = new ArrayList<List>();
	private ArrayList<CL> clsToRegister = new ArrayList<CL>();
	/*
	 * 
	 */
	
	public BulkRegister(Register register) {
		this.register = register;
		this.comparing = register.getConsciousness().getComparing();
	}

	/*
	 * 
	 */
	
	public void commit() {
		/*
		 * we put everything in the cache first
		 */
		Main.operations.getOperationsInJava().updateCache(pathsToRegister, ensemblesToRegister, listsToRegister, clsToRegister);
		/*
		 * we update the charges of the element all together to avoid conflicts in updates
		 * we do it before registering ensembles and paths so that they register their own charges on their side without duplicating it
		 */
		Main.operations.addChargesElement(chargesToUpdateElements, ensemblesToRegister);
		/*
		 * we register ensembles altogether to make it faster 
		 * and avoid any conflicts with the charges
		 */
		Main.client.indexBulkJson(Main.indexEnsemble, ensemblesToRegisterToJSON());
		/*
		 * we register paths altogether to make it faster 
		 * and avoid any conflicts with the charges
		 */
		Main.client.indexBulkJson(Main.indexPath, pathsToRegisterToJSON());
		/*
		 * we register the CLs
		 * no need to process it before as it has no impact on other variables we're registering
		 */
		Main.client.indexBulkJson(Main.indexCL, clsToRegisterToJSON());
		Main.operations.addChargesCL(chargesToUpdateCLs);
		/*
		 * we register the Lists
		 * and update the lists to which we added new elements
		 * 
		 * here lists are not in json yet because we had to update some of them when comparing and compared created new lists
		 */
		Main.client.indexBulkJson(Main.indexList, listsToRegisterToJSON());
		Main.operations.addElementsList(elementsToUpdateLists);
		/*
		 * updating the elements pointed of already existing elements
		 * (happens when there is a DIFFERENCE created on an existing element)
		 * 
		 * also we need a refresh_client at this point because the update_charges makes conflicts with this update
		 */
		Main.refresh_client();
		Main.operations.addLinkElements(linksToUpdateElements, ensemblesToRegister);
		/*
		 * we refresh the client before doing anything else so we sure the new registered elements are searchable for the following algorithms
		 * [EDIT] we won't need to do that anymore once we'll have a cache management algorithm, because refreshing synchronously is way too slow
		 */
		Main.refresh_client();
	}

	/*
	 * 
	 */
	
	public void addCharge(Element e, boolean isNewElement) {
		Logs.log("we add charge: "+max_id_charge);
		//
		if(e.getCharges() == null) e.setCharges(new ArrayList<Charge>());
		Charge charge = new Charge(max_id_charge, (Emotions.isPositive(register.getConsciousness()) ? 1 : -1));
		e.getCharges().add(charge);
		max_id_charge++;
		//
		if(!isNewElement) {
			chargesToUpdateElements.add(new UpdateChargeElement(e.getId(), charge));
		}
		//
		Logs.close_log();
	}
	
	public void addCharge(int id_element) {
		Logs.log("we add charge: "+max_id_charge);
		//
		Charge charge = new Charge(max_id_charge, (Emotions.isPositive(register.getConsciousness()) ? 1 : -1));
		max_id_charge++;
		chargesToUpdateElements.add(new UpdateChargeElement(id_element, charge));
		//
		Logs.close_log();
	}
	
	public void addElementToListToRegister(Element element) {
		for(List list : listsToRegister) {
			if(list.getId() == element.getList()) {
				list.getIds().add(element.getId());
				list.getTxts().add(element.getContent());
			}
		}
	}
	
	public void registerPath(Path path) {
		//we transform it into a json
		path.setId(max_id_path);
		max_id_path++;
		//we index it
		pathsToRegister.add(path);
	}
	
	/*
	 * here we will take all the cls of the consciousness
	 * and determine how to register them here
	 * note that it had no impact on the rest of the register algorithm
	 */
	private ArrayList<JSONObject> clsToRegisterToJSON() {
		Logs.log("we register the cls");
		//
		ArrayList<JSONObject> cls_jo = new ArrayList<JSONObject>();
		//
		for(CauseConsequence cc : register.getConsciousness().getAllCLs()) {
			CL cl_new = cc.getCl();
			/*
			 * if the cl already exist then we have to add charge to this one
			 * and register a new one being a copy of it with a new charge
			 * (works like elements)
			 * 
			 * else if it doesn't exist already we just register a new one
			 */
			if(cc.getCl().getId() != -1) {
				Logs.log("the cl is already existing so we just add charges and create a new one also later, id: "+cc.getCl().getId());
				//we add charges to the old cl
				ArrayList<Charge> chargesToAdd = createNewChargesCL(cc);
				for(Charge charge : chargesToAdd) {
					cc.getCl().getCharges().add(charge);
					chargesToUpdateCLs.add(new UpdateChargeCL(cc.getCl().getId(), charge));
				}
				/*
				 * we create a new one based on it 
				 * (it is not needed but it's cleaner as we want to keep the right one in allcls 
				 * to stay coherent even if we'll never use it anymore)
				 */
				cl_new = CopyObjects.copyObjectCl(cc.getCl());
				//
				Logs.close_log();
			}
			/*
			 * we update families if it's a new one as it comes from default reflexion 
			 * and it can have been created on families we just newly created in this register algorithm
			 */
			else {
				Logs.log("the cl is new so we change lists_cc, list_cause: "+comparing.get(cc.getCause()).getList()+", list_consequence: "+comparing.get(cc.getConsequence()).getList());
				//
				cl_new.setList_cause(comparing.get(cc.getCause()).getList());
				cl_new.setList_consequence(comparing.get(cc.getConsequence()).getList());
				//
				Logs.close_log();
			}
			//
			Logs.log("we add new charges to the new one, id: "+max_id_cl);
			//we add the charges to the new one
			cl_new.setId(max_id_cl);
			cl_new.setCharges(createNewChargesCL(cc));
			cl_new.setMaxCharge(max_id_charge-1);
			max_id_cl++;
			//
			clsToRegister.add(cl_new);
			cls_jo.add(JSONManipulation.fromCLToJSON(cl_new));
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
		//
		return cls_jo;
	}
	
	private ArrayList<Charge> createNewChargesCL(CauseConsequence cc){
		ArrayList<Charge> charges_new = new ArrayList<Charge>();
		charges_new.add(new Charge(max_id_charge, (Emotions.isPositive(register.getConsciousness()) ? 1 : -1)));
		max_id_charge++;
		/*
		 * if the consequence of the cl is on the past, 
		 * then it has been validaed so we add a charge 
		 * as it is non virtual anymore
		 */
		if(register.getIFirstElementVirtual() != -1 && cc.getConsequence() < register.getIFirstElementVirtual()) {
			charges_new.add(new Charge(max_id_charge, (Emotions.isPositive(register.getConsciousness()) ? 1 : -1)));
			max_id_charge++;
		}
		//
		return charges_new;
	}
	
	/*
	 * 
	 */
	
	private ArrayList<JSONObject> listsToRegisterToJSON(){
		ArrayList<JSONObject> jos = new ArrayList<JSONObject>();
		for(List list : listsToRegister) {
			jos.add(JSONManipulation.fromListToJSON(list));
		}
		return jos;
	}
	
	private ArrayList<JSONObject> ensemblesToRegisterToJSON(){
		ArrayList<JSONObject> jos = new ArrayList<JSONObject>();
		for(Ensemble e : ensemblesToRegister) {
			jos.add(JSONManipulation.fromEnsembleToJSON(e));
		}
		return jos;
	}
	
	private ArrayList<JSONObject> pathsToRegisterToJSON() {
		ArrayList<JSONObject> jos = new ArrayList<JSONObject>();
		for(Path p : pathsToRegister) {
			jos.add(JSONManipulation.fromPathToJSON(p));
		}
		return jos;
	}
	
	/*
	 * 
	 */

	public int getMax_id_ensemble() {
		return max_id_ensemble;
	}

	public void setMax_id_ensemble(int max_id_ensemble) {
		this.max_id_ensemble = max_id_ensemble;
	}

	public int getMax_id_element() {
		return max_id_element;
	}

	public void setMax_id_element(int max_id_element) {
		this.max_id_element = max_id_element;
	}

	public int getMax_id_list() {
		return max_id_list;
	}

	public void setMax_id_list(int max_id_list) {
		this.max_id_list = max_id_list;
	}

	public int getMax_id_charge() {
		return max_id_charge;
	}

	public void setMax_id_charge(int max_id_charge) {
		this.max_id_charge = max_id_charge;
	}
	
	public ArrayList<List> getListsToRegister(){
		return this.listsToRegister;
	}
	
	public void setListsToRegister(ArrayList<List> listsToRegister){
		this.listsToRegister = listsToRegister;
	}
	
	public ArrayList<Ensemble> geEnsemblesToRegister(){
		return this.ensemblesToRegister;
	}
	
	public void setEnsemblesToRegister(ArrayList<Ensemble> ensemblesToRegister){
		this.ensemblesToRegister = ensemblesToRegister;
	}
	
	public ArrayList<UpdateElementList> getElementsToUpdateLists(){
		return this.elementsToUpdateLists;
	}
	
	public void setElementsToUpdateLists(ArrayList<UpdateElementList> elementsToUpdateLists){
		this.elementsToUpdateLists = elementsToUpdateLists;
	}
	
	public ArrayList<UpdateChargeElement> getChargesToUpdateElements(){
		return this.chargesToUpdateElements;
	}
	
	public void setChargesToUpdateElements(ArrayList<UpdateChargeElement> chargesToUpdateElements){
		this.chargesToUpdateElements = chargesToUpdateElements;
	}
	
	public ArrayList<UpdateChargeCL> getChargesToUpdateCLs(){
		return this.chargesToUpdateCLs;
	}
	
	public void setChargesToUpdateCLs(ArrayList<UpdateChargeCL> chargesToUpdateCLs){
		this.chargesToUpdateCLs = chargesToUpdateCLs;
	}

	public ArrayList<Element> getLinksToUpdateElements() {
		return linksToUpdateElements;
	}

	public void setLinksToUpdateElements(ArrayList<Element> linksToUpdateElements) {
		this.linksToUpdateElements = linksToUpdateElements;
	}
	
	/*
	 * classes for easier bulkIndexing of charges
	 */

	public static class UpdateChargeElement {
		
		public int id_element;
		public Charge charge;
		
		public UpdateChargeElement(int id_element, Charge charge) {
			this.id_element = id_element;
			this.charge = charge;
		}
		
	}
	
	public static class UpdateChargeCL {
		
		public int cl_id;
		public Charge charge;
		
		public UpdateChargeCL(int cl_id, Charge charge) {
			this.cl_id = cl_id;
			this.charge = charge;
		}
		
	}
	
	public static class UpdateElementList {
		
		public int list;
		public int element_id;
		public String element_txt;
		
		public UpdateElementList(int list, int element_id, String element_txt) {
			this.list = list;
			this.element_id = element_id;
			this.element_txt = element_txt;
		}
		
	}
	
}
