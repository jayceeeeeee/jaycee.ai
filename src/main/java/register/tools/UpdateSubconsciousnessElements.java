package register.tools;

import java.util.ArrayList;

import consciousness.Subconsciousness;
import db.structure.CL;
import db.structure.Charge;
import db.structure.Element;
import db.structure.List;
import db.structure.Path;
import db.structure.Path.ElementPath;
import exceptions.UpdateDuplicationException;
import exceptions.UpdateLinkConflictException;
import exceptions.UpdateListException;
import reflexion.tools.CauseConsequence;
import register.UpdateSubconsciousness;
import register.tools.BulkRegister.UpdateChargeCL;
import register.tools.BulkRegister.UpdateChargeElement;
import register.tools.BulkRegister.UpdateElementList;

public class UpdateSubconsciousnessElements {
	
	UpdateSubconsciousness updateSubconsciousness;
	/*
	 * for ease of use
	 */
	BulkRegister bulkRegister;
	Subconsciousness subconsciousness;

	public UpdateSubconsciousnessElements(UpdateSubconsciousness updateSubconsciousness) {
		this.updateSubconsciousness = updateSubconsciousness;
		this.bulkRegister = updateSubconsciousness.getRegister().getBulkRegister();
		this.subconsciousness = updateSubconsciousness.getRegister().getSubconsciousness();
	}
	
	/*
	 * 
	 */
	
	public void start() {
		//
		for(Element el : subconsciousness.getCompared()) {
			updateElement(el);
		}
		for(Element el : subconsciousness.getCompared().getPathInit().getEm()) {
			updateElement(el);
		}
		if(subconsciousness.getCompared().getPathInit().getEl() != null) {
			for(Element el : subconsciousness.getCompared().getPathInit().getEl()) {
				updateElement(el);
			}
		}
		updatePathInit(subconsciousness.getCompared().getPathInit());
		//
		for(CauseConsequence cc : subconsciousness.getAllCLs()) {
			updateCL(cc.getCl());
			updateLists(cc);
		}
	}

	/*
	 * 
	 */
	
	private void updatePathInit(Path path) {
		for(UpdateChargeElement uce : bulkRegister.getChargesToUpdateElements()) {
			/*
			 * for em
			 */
			boolean found_in_em = false;
			for(ElementPath ep : path.getEmElements()) {
				if(ep.getId() == uce.id_element) {
					updateDuplicationException(path.getCharges(), uce.charge.getId());
					path.getEmAggregatedElmts().get(ep.getKeyAggregated()).add(uce.charge.getId());
					path.getCharges().add(uce.charge.getId());
					if(uce.charge.getId() > path.getEmMaxCharge()) path.setEmMaxCharge(uce.charge.getId());
					found_in_em = true;
					break;
				}
			}
			/*
			 * for el
			 */
			if(!found_in_em) {
				for(ElementPath ep : path.getElElements()) {
					if(ep.getId() == uce.id_element) {
						updateDuplicationException(path.getElAggregatedElmts().get(ep.getKeyAggregated()), uce.charge.getId());
						path.getElAggregatedElmts().get(ep.getKeyAggregated()).add(uce.charge.getId());
						if(uce.charge.getId() > path.getElMaxCharge()) path.setElMaxCharge(uce.charge.getId());
						break;
					}
				}
			}
		}
	}

	private void updateLists(CauseConsequence cc) {
		for(UpdateElementList uel : bulkRegister.getElementsToUpdateLists()) {
			List l_cause = cc.getListCause();
			List l_consequence = cc.getListConsequence();
			//
			if(l_cause.getId() == uel.list) {
				updateListException(l_cause.getIds(), uel.element_id);
				l_cause.getIds().add(uel.element_id);
				l_cause.getTxts().add(uel.element_txt);
				break;
			}
			else if(l_consequence.getId() == uel.list) {
				l_consequence.getIds().add(uel.element_id);
				l_consequence.getTxts().add(uel.element_txt);
				break;
			}
		}
	}

	private void updateCL(CL cl) {
		for(UpdateChargeCL ucc : bulkRegister.getChargesToUpdateCLs()) {
			//
			if(cl.getId() == ucc.cl_id) {
				updateDuplicationException(cl.getCharges(), ucc.charge.getId());
				cl.getCharges().add(ucc.charge);
				break;
			}
		}
	}
	
	private void updateElement(Element element) {
		for(UpdateChargeElement uce : bulkRegister.getChargesToUpdateElements()) {
			if(uce.id_element == element.getId()) {
				updateDuplicationException(element.getCharges(), uce.charge.getId());
				element.getCharges().add(uce.charge);
				break;
			}
		}
		for(Element el_new : bulkRegister.getLinksToUpdateElements()) {
			if(el_new.getId() == element.getId()) {
				updateLinkConflictException(element);
				element.setElement_pointed(el_new.getElement_pointed());
				element.setList_pointed(el_new.getList_pointed());
				break;
			}
		}
	}
	
	/*
	 * 
	 */
	
	private void updateListException(ArrayList<Integer> list_ids, int element_id) {
		try {
			for(int i=0; i<list_ids.size(); i++) {
				if(list_ids.get(i) == element_id) throw new UpdateListException();
			}
		}
		catch(UpdateListException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private void updateLinkConflictException(Element element) {
		try {
			if(element.getElement_pointed() != -1) throw new UpdateLinkConflictException();
		}
		catch(UpdateLinkConflictException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private void updateDuplicationException(ArrayList<Charge> charges, int charge_id) {
		try {
			for(Charge c : charges) {
				if(c.getId() == charge_id) throw new UpdateDuplicationException();
			}
		}
		catch(UpdateDuplicationException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private void updateDuplicationException(java.util.List<Integer> charges, int charge_id) {
		try {
			for(int i=0; i<charges.size(); i++) {
				if(charges.get(i) == charge_id) throw new UpdateDuplicationException();
			}
		}
		catch(UpdateDuplicationException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
}
