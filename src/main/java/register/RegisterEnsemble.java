package register;

import consciousness.Compared;
import consciousness.Comparing;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import exceptions.ElementComparingNotNewException;
import logs.Logs;
import register.tools.BulkRegister;
import register.tools.BulkRegister.UpdateElementList;

public class RegisterEnsemble {
	
	private Register register;
	private Ensemble ensemble;
	private int id_el;
	private int beginning_virtual;
	/*
	 * for ease of use
	 */
	private BulkRegister bulkRegister;
	private Comparing comparing;
	private Compared compared;

	public RegisterEnsemble(Register register, Ensemble ensemble, int id_el) {
		this.register = register;
		this.ensemble = ensemble;
		this.id_el = id_el;
		//
		this.comparing = register.getConsciousness().getComparing();
		this.compared = register.getConsciousness().getCompared();
		this.bulkRegister = register.getBulkRegister();
		
	}

	/*
	 * we add charges only when asked 
	 * (usually when we register el we don't add anything as this is only for consistency purpose)
	 * 
	 * also add charges when we are on a new element anyway, 
	 * we cannote have in base elements withtou charges
	 */
	public boolean start() {
		Logs.log("Registering a new ensemble, class: "+ensemble.getClass()+", id: "+ensemble.getId()+", content: "+ensemble.getContent());
		/*
		 * we determine if there are virtual elements and form where in the ensemble
		 * we set it to the size of the ensemble by default so it never gets triggered by default
		 * 
		 * note that it is possible that an element is overlapping on the present_cursor
		 * in that case we will count it as real (like in the reflexion algorithm so it stays congruent)
		 */
		beginning_virtual = ensemble.size();
		if(ensemble.getClass() == Comparing.class && register.getIFirstElementVirtual() != -1) {
			beginning_virtual = register.getIFirstElementVirtual();
		}
		//we test first if it is new or not
		boolean isNew = ensemble.isNew(id_el);
		//we set ids of ensemble+elements and charges of elements beforehand and families of elements also
		if(isNew) {
			Logs.log("ensemble is new so we add new id: "+bulkRegister.getMax_id_ensemble());
			//
			ensemble.setId(bulkRegister.getMax_id_ensemble());
			bulkRegister.setMax_id_ensemble(bulkRegister.getMax_id_ensemble()+1);
			//
			Logs.close_log();
		}
		//
		for(int i=0; i<ensemble.size(); i++) {
			registerElement(ensemble.get(i), i);
		}
		//
		if(isNew) {
			Logs.log("ensemble is new so we register it, id: "+ensemble.getId());
			//we index it (more precisely we store it for later bulkindex)
			bulkRegister.geEnsemblesToRegister().add(ensemble);
			//
			Logs.close_log();
		}
		Logs.close_log();
		//
		return isNew;
	}
	
	/*
	 * 
	 */
	
	private void registerElement(Element element, int i) {
		//if the element is empty we don't care bcz we won't register it anyway
		if(!element.getContent().equals("")) {
			Logs.log("element i: "+i+", txt: "+element.getContent()+", element_pointed: "+element.getElement_pointed()+", id: "+element.getId());
			//if the element is new (always the case in comparing)
			boolean is_new_element = (element.getId() == -1);
			boolean new_link = is_new_element;
			if(is_new_element) {
				registerNewElement(element, i);
			}
			/*
			 * else if it exists we just add charges in the whole db if we have to
			 * and we avoid adding charges on elements of the compared that are not part of an EQUIVALENCE
			 * but anyway elements of comparing will always be new so we'll never enter this condition in the comparing
			 * 
			 * and if this is just a normal ensemble then we don't add anything either
			 * 
			 * note that here we also update the db because it won't be done anywhere else later
			 * since don't forget that we have redudancy concerning elements and charges so if we add charges somewhere
			 * we have to do it everywhere else
			 */
			else if(ensemble.getClass() == Compared.class) {
				//if we are on an equivalence in the compared and the element is not new then we have to add charges
				if(comparing.get(i).getContent().equals(element.getContent())) {
					//
					Logs.log("the element already exists so we just add charges if this is an equivalence comparing/compared, ensemble_id: "+ensemble.getId()+", element_charges: "+element.printCharges());
					/*
					 * we only add one charge because it is a virtual element
					 * and if this was an equivalence of a virtual element already then we don't add anything because it is virtual on virtual
					 */
					if(i < beginning_virtual) bulkRegister.addCharge(element, false);
					//
					Logs.close_log();
				}
				/*
				 * if there is a new pointed element that we put no this element then we have to update it in the db
				 * without having to create a new element
				 * because if there was already a pointed element on it then magnetization_element wouldn't have triggered first so nothing changes
				 */
				if(element.isNewLink()) {
					Logs.log("the link is new so we update it: element_pointed: "+element.getElement_pointed());
					//we update the list in the db
					bulkRegister.getLinksToUpdateElements().add(element);
					//we indicate it's new for add_charge below
					new_link = true;
					//
					Logs.close_log();
				}
			}
			//it cannot be not new and in the comparing
			else if(ensemble.getClass() == Comparing.class) elementComparingNotNewException();
			//
			Logs.close_log();
			/*
			 * we add charges to the element pointed if this is not an equivalence
			 * and if this solves the pb of the difference by being on same list for both elements of the pair
			 * or if it is simply a new link made by the magnetization_elements
			 */
			addChargeElementPointed(i, beginning_virtual, new_link);
		}
	}

	private void registerNewElement(Element element, int i) {
		Logs.log("element is new so we set a new id: "+bulkRegister.getMax_id_element());
		//
		element.setId(bulkRegister.getMax_id_element());
		bulkRegister.setMax_id_element(bulkRegister.getMax_id_element()+1);
		/*
		 * we add new family only in compared 
		 * or in comparing if in compared its empty element on the pair
		 * (or if it is just a normal ensemble (happens with the els))
		 */
		if(ensemble.getClass() == Compared.class || 
				(ensemble.getClass() == Comparing.class && compared.get(i).getContent().equals("")) ||
				ensemble.getClass() == Ensemble.class) {
			//
			Logs.log("we add new family: "+bulkRegister.getMax_id_list());
			//
			element.setList(bulkRegister.getMax_id_list());
			//we create a new list to register for this new family
			List list = new List(bulkRegister.getMax_id_list(), element.getId(), element.getContent());
			bulkRegister.getListsToRegister().add(list);
			bulkRegister.setMax_id_list(bulkRegister.getMax_id_list()+1);
			//
			Logs.close_log();
		}
		/*
		 * else that means we're in a comparing on a pair of CHANGE 
		 * so we take back the family from the compared if element is not empty (filtered above already)
		 * 
		 * note that it has already been inherited in the merge() algorithm sometimes if pathinit was corresponding
		 * that's why we test if family == -1
		 */
		else if(element.getList() == -1) {
			Logs.log("we add the family of the compared: "+compared.get(i).getList());
			//
			element.setList(compared.get(i).getList());
			//so here we add the element to the list we normally just created before
			bulkRegister.addElementToListToRegister(element);
			//
			Logs.close_log();
		}
		/*
		 * else that means that it has been inherited already from the merge() algorithm
		 * so that it has already a registered family
		 */
		else {
			Logs.log("family already inherited from db: "+compared.get(i).getList());
			//
			bulkRegister.getElementsToUpdateLists().add(new UpdateElementList(compared.get(i).getList(), element.getId(), element.getContent()));
			//
			Logs.close_log();
		}
		//
		Logs.log("we add charges to the element");
		//we have to add charges anyway because it is new
		bulkRegister.addCharge(element, true);
		if(i < beginning_virtual) bulkRegister.addCharge(element, true);
		//
		Logs.close_log();
		Logs.close_log();
	}

	/*
	 * 
	 */
	
	private void addChargeElementPointed(int i, int beginning_virtual, boolean new_link) {
		if(
				(
					ensemble.getClass() == Compared.class && 
					compared.get(i).getElement_pointed() != -1 && 
					compared.get(i).getElement_pointed() != comparing.get(i).getElement_pointed() &&
					/*
					 * if in compared we have to check if the link is new 
					 * or if not if it solves the pb of the difference
					 * 	so we treat it like an equivalence
					 */
					(new_link || compared.get(i).getList_pointed() == comparing.get(i).getList_pointed())
				)
				|| 
				(
					ensemble.getClass() == Comparing.class && 
					comparing.get(i).getElement_pointed() != -1 && 
					comparing.get(i).getElement_pointed() != compared.get(i).getElement_pointed()
					//no need to test if new link or if it solves the problem of the DIFFERENCE since here it is always new in the comparing anw
				)
			) {
			//
			Element element = ((ensemble.getClass() == Compared.class) ? compared.get(i) : comparing.get(i));
			bulkRegister.addCharge(element.getElement_pointed());
			if(i < beginning_virtual) bulkRegister.addCharge(element.getElement_pointed());
		}
	}
	
	/*
	 * 
	 */
	
	private void elementComparingNotNewException() {
		try {
			throw new ElementComparingNotNewException();
		}
		catch(ElementComparingNotNewException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}

	/*
	 * 
	 */

	public Register getRegister() {
		return register;
	}

	public void setRegister(Register register) {
		this.register = register;
	}
	
}
