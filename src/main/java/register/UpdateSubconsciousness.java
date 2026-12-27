package register;

import consciousness.Comparing;
import consciousness.Subconsciousness;
import consciousness.tools.EnsembleComparison.ExtendedOn;
import db.structure.Ensemble;
import db.structure.Path;
import logs.Logs;
import register.tools.UpdateSubconsciousnessElements;
import tools.PairType;
import tools.PairType.Pair;

public class UpdateSubconsciousness {

	private Register register;
	private Path path_comparing;
	/*
	 * for ease of use
	 */
	//if it's not null we'll have to update potentially the elel of its comparing with the el of the consciousness comparing
	private Subconsciousness subconsciousness;
	private Comparing comparing;

	public UpdateSubconsciousness(Register register, Path path_comparing) {
		this.register = register;
		this.path_comparing = path_comparing;
		this.comparing = register.getConsciousness().getComparing();
		this.subconsciousness = register.getSubconsciousness();
	}

	/*
	 * here we handle all the post-registration particular cases that happen because of magnetizations on present
	 * 
	 * here the elel can be = -1 if we magnetized on the present two consecutive times
	 * so now that we registered the previous consciousness
	 * we can update the elel using them so now they become real ensembles correctly registered both in db and java
	 * 
	 * this was the whole purpose of buffering elel everytime, it's for this particular case
	 * 
	 * also it is possible that we register some elements that are partially corresponding to the el+em of the subconsciousness
	 * 	in that case we'll have to update it as well so it can reuse its family and inherits the charges also
	 * 	it can also be both for the comparing and compared depending on if we magnetized on the present or not
	 * 		in this last case, the new compared will simply be the comparing we just registered basically
	 * 		+don't forget for what belongs to the new el+compared to also update its pathinit
	 * 		so that even during the process nothing will be lost
	 */
	public void start() {
		Logs.log("we update subconsciousness");
		//if we are in a prioritization
		if(subconsciousness != null) {
			Logs.log(""+
					"sub_comparing: "+subconsciousness.getComparing().getContent()+
					", sub_comparing_id: "+subconsciousness.getComparing().getId()+
					", sub_compared: "+subconsciousness.getCompared().getContent()+
					", sub_compared_id: "+subconsciousness.getCompared().getId()+
					", sub_pathinit: "+subconsciousness.getCompared().getPathInit().getTxt()+
					", sub_pathinit_id: "+subconsciousness.getCompared().getPathInit().getId()+
					(
						(subconsciousness.getCompared().getPathInit().getEl() != null) ? 
						(", sub_pathinit_el: "+subconsciousness.getCompared().getPathInit().getEl().getContent()+
						", sub_pathinit_el_id: "+subconsciousness.getCompared().getPathInit().getElId())
						:
						", sub_pathinit_el: null"
					)+
					", sub_pathinit_em: "+subconsciousness.getCompared().getPathInit().getEmTxt()+
					", sub_pathinit_em_id: "+subconsciousness.getCompared().getPathInit().getEmId());
			Logs.close_log();
			Logs.log(""+
					(
						(path_comparing.getEl() != null) ? 
						("path_comparing_el: "+path_comparing.getEl().getContent()+
						", path_comparing_el_id: "+path_comparing.getElId())
						:
						", path_comparing_el: null"
					)+
					", path_comparing_em: "+path_comparing.getEmTxt()+
					", path_comparing_em_id: "+path_comparing.getEmId());
			Logs.close_log();
			/*
			 * if the elel of subconsciousness is = -1
			 * then that means we're on a double magnetization in present consecutively
			 * so we have to update the elel of new comparing/compared with the el of the current one we registered
			 * 
			 * note that it will also indeed happen for the compared 
			 * because the compared will be cut by cutconsciousness sometimes
			 * and therefore have the exact same elel as the comparing
			 * but it won't be cut all the time btw, it is possible that the comparing just magnetized on the first carac of the compared
			 */
			updateElels();
			/*
			 * now:
			 * 	either:
			 * 		we are on a first magnetization on present so el=-1 of subconsciousness and we have to test if we can reuse element of the current comparing on el of the new subconsciousness
			 * 		we are on the second magnetization on present, but we have to test exactly the same thing as above
			 * 	or we're on a normal magnetization but with a non-full extension so el=-1 as well and we have to test the same thing
			 * 	or we're on a full extension so elel is same for both but el has to be updated if it is a new one (id=-1)
			 * 		and in this last case we then should update the el of the new comparing also by setting it up to the el of the current one if it was a new ensemble
			 * 
			 * note that we don't test if it corresponds to the new comparing because it will be done for the compared already
			 * and then it would create an exception where an element of the comparing is the same as the one of its compared
			 * which is like a magnetization on yourself, this is impossible and not what we want
			 */
			Logs.log("we update el of the sub_comparing");
			//
			ResultUpdateEl result_update_el_comparing = updateEl(subconsciousness.getComparing().getEl(), subconsciousness.getComparing().getExtendedOn());
			if(result_update_el_comparing.el != null) subconsciousness.getComparing().setEl(result_update_el_comparing.el);
			//
			Logs.close_log();
			/*
			 * if subconsciousness.pathinit = -1
			 * then that means that we just magnetized on the present
			 * and in that case we should:
			 * 	- replace the pathinit by this comparing+el we just registered
			 *  - replace the elements of the new el+compared by what is corresponding in this comparing we just registered
			 *  
			 *  note that all of this can change later if new comparison is made
			 *  however we will have the right pathinit since we updated it there, so it will work well
			 *  and yes we still need to update here because if there is no more comparison anymore then it won't use the right elements
			 *  it works like the merging algorithm but simpler and without needing the diffinthree
			 *  because here we only update the ids+charges+lists of the elements but the previous comparison already had the right path otherwise
			 *  so it already made the diffs
			 *  so here we just have to update the elements and also some element properties the comparing so it inherits it
			 *  
			 *  note also that here subconsciousness.pathinit cannot be null, as it would have not been prioritized in consciousness otherwise
			 */
			if(subconsciousness.getCompared().getPathInit().getId() == -1) {
				Logs.log("the new magnetization is on the present so we set sub_compared_pathinit to path_comparing");
				//replace pathinit by the path we just registered of the comparing
				subconsciousness.getCompared().setPathInit(path_comparing);
				//
				Logs.log("we update el of sub_compared");
				//
				ResultUpdateEl result_update_el_compared = updateEl(subconsciousness.getCompared().getEl(), subconsciousness.getCompared().getExtendedOn());
				if(result_update_el_compared.el != null) subconsciousness.getCompared().setEl(result_update_el_compared.el);
				int i = result_update_el_compared.i;
				//
				Logs.close_log();
				/*
				 * then we check if the compared as corresponding elements with the comparing
				 * in both cases
				 * length_diffed_el_new_compared is 0 if the el is not diffed (same elel for both new_compared and comparing)
				 * 	as that means we must begin from the start of the comparing to test the correspondances here then
				 */
				Logs.log("we try to copy elements we can from the comparing to the new_compared");
				//
				updateCompared(i);
				//
				Logs.close_log();
				Logs.close_log();
			}
			/*
			 * else we still see if we have to update some elements independently 
			 * as some might have been updated 
			 * because elements can belong to multiple ensembles by definition
			 */
			else {
				UpdateSubconsciousnessElements updateSubconsciousnessElements = new UpdateSubconsciousnessElements(this);
				updateSubconsciousnessElements.start();
			}
		}
		//
		Logs.close_log();
	}

	//here don't forget that we assume it was a magnetization on present because of previous conditions
	private void updateCompared(int i) {
		Logs.log("sub_compared: "+subconsciousness.getCompared().getContent()+
				", sub_comparing: "+subconsciousness.getComparing().getContent()+
				", path_comparing: "+path_comparing.getTxt()+
				", extendedOn_sub_compared: "+subconsciousness.getCompared().getExtendedOn());
		//
		Ensemble new_compared = subconsciousness.getCompared();
		Ensemble new_comparing = subconsciousness.getComparing();
		/*
		 * we set up the elngth we have to take into account while considering the position of the elements in the path_comparing
		 * to test their equivalence
		 */
		int length_els_new_compared = 0;
		/*
		 * if(subconsciousness.getComparedExtendedOn() == ExtendedOn.ON_EL) 
		 * then don't need to change the value, it is 0
		 * and i will be equal to 0 also because in updateEl that means we didn't even enter the condition where el = -1
		 * 
		 * else:
		 */
		if(subconsciousness.getCompared().getExtendedOn() == ExtendedOn.BEFORE_EM || subconsciousness.getCompared().getExtendedOn() == ExtendedOn.ON_EM) {
			length_els_new_compared = subconsciousness.getCompared().getEl().getContent().length();
		}
		else if(subconsciousness.getCompared().getExtendedOn() == ExtendedOn.AFTER_EM) {
			length_els_new_compared = 
					((subconsciousness.getCompared().getElel() == null) ? 0 : subconsciousness.getCompared().getElel().getContent().length()) + 
					subconsciousness.getCompared().getEl().getContent().length();
			//here we have to update i because in updateEl it didn't take into account el in this case where el_new_compared has been diffed on the current comparing
			i += ((subconsciousness.getCompared().getElel() == null) ? 0 : subconsciousness.getCompared().getElel().size());
		}
		//
		Logs.log("length_els_sub_compared: "+length_els_new_compared);
		Logs.close_log();
		//here we have to use the full path because the compared could have extended on both its el and em
		Ensemble ensemble_path_comparing = path_comparing.pathToEnsemble();
		//
		for(int j=i; j<ensemble_path_comparing.size(); j++) {
			//
			Logs.log("element_path_comparing, j: "+j+", content: "+ensemble_path_comparing.get(j).getContent());
			//
			for(int k=0; k<new_compared.size(); k++) {
				/*
				 * we add the length of el for the position if it was a diffed one and therefore on the comparing too
				 * and we check if there is any element we can inehrit from the pathinit to the compared
				 * like in the emrge() algorithm
				 */
				if(!ensemble_path_comparing.get(j).getContent().equals("") && 
						ensemble_path_comparing.get(j).getPosition() == length_els_new_compared+new_compared.get(k).getPosition() && 
								ensemble_path_comparing.get(j).getContent().equals(new_compared.get(k).getContent())) {
					//
					Logs.log("we found a correspondance: "+ensemble_path_comparing.get(j).getContent()+", position in sub_compared :"+new_compared.get(k).getPosition());
					//we copy the element and we keep its original position
					int real_position = new_compared.get(k).getPosition();
					new_compared.set(k, ensemble_path_comparing.get(j));
					new_compared.get(k).setPosition(real_position);
					/*
					 * we inherit the list from the compared to the corresponding element of the comparing if this is an equivalence
					 * like in the merge() algorithm
					 * 
					 * we don't update non equivalence, like in merge (except for the list if this is a difference)
					 * because in that case it will just use magnetizeElements() in consciousness just after in the same way
					 */
					Pair pairType = PairType.determinePair(new_comparing.get(k), new_compared.get(k));
					//
					Logs.log("we update in the sub_comparing too if on a CHANGE: element_sub_comparing: "+new_comparing.get(k).getContent()+", pair_type: "+pairType);
					//
					if(pairType == Pair.EQUIVALENCE) {
						new_comparing.get(k).setList(ensemble_path_comparing.get(j).getList());
						new_comparing.get(k).setElement_pointed(ensemble_path_comparing.get(j).getElement_pointed());
						new_comparing.get(k).setList_pointed(ensemble_path_comparing.get(j).getList_pointed());
					}
					else if(pairType == Pair.DIFFERENCE) {
						new_comparing.get(k).setList(new_compared.get(k).getList());
					}
					//
					Logs.close_log();
					Logs.close_log();
				}
			}
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}

	private ResultUpdateEl updateEl(Ensemble el, ExtendedOn extendedOn) {
		Logs.log("extendedOn: "+extendedOn+
				(
					(el == null) ?
					", el: null"
					:
					(", el: "+el.getContent()+
					", el_id: "+el.getId())
				)
				);
		//
		int i = 0;
		Ensemble el_updated = null;
		//note that if new_comparing_el is null then that means it is fully extended, but no need to update a null with another null
		if(el != null && 
				el.getId() == -1) {
			/*
			 * if fully extended on the whole path_comparing (so until beginning of el_comparing)
			 * then we have nothing to do because el has already been set to the elel of the comparing
			 * and the elel of the comparing cannot be newly registered or anything, it existed already before this Registration
			 */
			if(extendedOn == ExtendedOn.ON_EM) {
				Logs.log("el is ON_EM so we replace it by comparing_el: "+comparing.getEl().getContent()+", comparing_el_id: "+comparing.getEl().getId());
				//we update el to the el of the present comparing which are the same then
				el_updated = comparing.getEl();
				i = comparing.getEl().size();
				//
				Logs.close_log();
			}
			/*
			 * else that means we have a diffed el, 
			 * either from el_comparing or from comparing depending on where we begin
			 * so we copy the corresponding elements from el_comparint/comparing to new_el_comparing
			 * 
			 * note that we cannot be extended ON_EL otherwise el wouldn't be -1
			 */
			else {
				Logs.log("el_new_comparing is new and diffed so we try to copy partially the comparing to it");
				//
				Ensemble ensemble_to_merge_with;
				el_updated = el;
				//if begin before comparing then we merge with the el of the comparing
				if(extendedOn == ExtendedOn.BEFORE_EM) {
					Logs.log("el was extended BEFORE_EM so we merge it with comparing_el: "+comparing.getEl().getContent()+", comparing_el_id: "+comparing.getEl().getId());
					//
					ensemble_to_merge_with = comparing.getEl();
					//
					Logs.close_log();
				}
				/*
				 * else if AFTER_EM (begin after comparing (here we are forcibly in AFTER_EM bcz of previous conditions))
				 * then we merge with the comparing itself
				 */
				else {
					Logs.log("el was extended AFTER_EM so we merge it with comparing: "+comparing.getContent()+", comparing_id: "+comparing.getId());
					//
					ensemble_to_merge_with = comparing;
					//
					Logs.close_log();
				}
				//we merge what we can
				while(i < el.size() && ensemble_to_merge_with.get(i).getContent().equals(el.get(i).getContent())) {
					Logs.log("element: i: "+i+", content: "+ensemble_to_merge_with.get(i).getContent());
					//
					el.set(i, ensemble_to_merge_with.get(i));
					i++;
					//
					Logs.close_log();
				}
				//
				Logs.close_log();
			}
		}
		//
		Logs.close_log();
		//
		return new ResultUpdateEl(i, el_updated);
	}

	private void updateElels() {
		Logs.log("we update elels");
		//
		if(subconsciousness.getComparing().getElel() != null && subconsciousness.getComparing().getElel().getId() == -1) {
			//
			Logs.log("we update the elel of the subconsciousness comparing if it was equal to -1 with the el of this comparing"+
					", sub_comparing_elel: "+subconsciousness.getComparing().getElel().getContent()+
					", comparing_el: "+comparing.getEl().getContent()+
					", comparing_el_id: "+comparing.getEl().getId());
			//that means we just registered it here as the el of the current comparing, so we update it
			subconsciousness.getComparing().setElel(comparing.getEl());
			//
			Logs.close_log();
		}
		if(subconsciousness.getCompared().getElel() != null && subconsciousness.getCompared().getElel().getId() == -1) {
			//
			Logs.log("we update the elel of the subconsciousness compared if it was equal to -1 with the el of this comparing"+
					", sub_compared_elel: "+subconsciousness.getCompared().getElel().getContent()+
					", comparing_el: "+comparing.getEl().getContent()+
					", comparing_el_id: "+comparing.getEl().getId());
			//that means we just registered it here as the el of the current comparing, so we update it
			subconsciousness.getCompared().setElel(comparing.getEl());
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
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
	
	/*
	 * 
	 */
	
	private class ResultUpdateEl {
		
		public int i;
		public Ensemble el;
		
		public ResultUpdateEl(int i, Ensemble el) {
			this.i = i;
			this.el = el;
		}
		
	}
	
}
