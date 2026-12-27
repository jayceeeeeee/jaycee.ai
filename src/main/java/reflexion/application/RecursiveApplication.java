package reflexion.application;

import java.util.ArrayList;
import java.util.Iterator;

import consciousness.Comparing;
import consciousness.Consciousness;
import db.structure.List;
import db.structure.List.ShiftResult;
import exceptions.NotRightListException;
import logs.Logs;
import reflexion.tools.CauseConsequence;
import reflexion.tools.RatioFunction;
import tools.CopyObjects;

public class RecursiveApplication {
	
	private ApplyCL applyCL;
	/*
	 * for ease of use
	 */
	private Consciousness consciousness;
	private Comparing comparing;
	private ArrayList<CauseConsequence> allCLs;
	private int cause_initial;
	private int shift_initial;
	private boolean worked = false;

	/*
	 * cause initial here is the consequence couple of the CL application in ApplyCL
	 */
	public RecursiveApplication(ApplyCL applyCL) {
		this.applyCL = applyCL;
		this.cause_initial = applyCL.getCc().getConsequence();
		this.shift_initial = applyCL.getShift_consequence();
		/*
		 * 
		 */
		this.consciousness = CopyObjects.copyObjectConsciousness(applyCL.getConsciousness());
		this.comparing = this.consciousness.getComparing();
		this.allCLs = this.consciousness.getAllCLs();
	}
	
	/*
	 * note that here if application can't work we'll just delete the CL (not add it at least)
	 */
	public void start() {
		Logs.log("we start recursive application");
		/*
		 * here even if the CL we are now applying has not been commited to the ensembles,
		 * we don't have to change the cause elements as:
		 * 	for the cause it has naturally been done already
		 * and for the consequence, we don't do it beforehand as we need to process the shift from scratch in the first applyShift()
		 * but we'll do it afterhand in applyCL.commitChanges() like the rest
		 * and same for cl: changing the cl or adding it to the list of allcls is useless as we only shift on its right
		 * and it will be done after in the applyCL algorithm
		 */
		//now we can do the recursive application
		worked = recursiveApplication(cause_initial, shift_initial);
		//
		Logs.close_log();
	}
	
	/*
	 * shift here is not the total shift but only the shift we add bcz of the CL we're trying to apply
	 * 
	 * also note that we cannot be here if we're in the past
	 * as the past is only a confirmation of a shift and no combinations are possible
	 * so here we only work in the future
	 * so no need to test anything about the past
	 */
	private boolean recursiveApplication(int cause, int shift_cause) {
		Logs.log("recursion: cause: "+cause+", shift_cause: "+shift_cause);
		/*
		 * we apply recursively all the CL that our shift is the cause of
		 * 
		 * and we don't need to do any recursion on other implicit ensembles
		 * 	since they are already integrated with a complete function
		 * 	so we just have to reuse it
		 * 
		 * note also that we only compute the consequences not the causes of our shift
		 */
		//we use iterator here as we remove keys from the map during the loop
		Iterator<CauseConsequence> iterator = allCLs.iterator();
		while(iterator.hasNext()) {
			CauseConsequence cc = iterator.next();
			//if we have a cl here for which cause is on our shift
			if(cc.getCause() == cause) {
				//
				Logs.log("we have a CL on this cause of key: "+cc.getKey()+", and id: "+cc.getCl().getId());
				//we apply the shift and see how it would be
				ShiftsInformations shiftsInformations = applyShift(cc, shift_cause);
				//if it worked
				if(shiftsInformations != null) {
					Logs.log("the shift has worked so we can apply it");
					applyChange(cc, shiftsInformations);
					//and finally apply the recursion
					if(!recursiveApplication(cc.getConsequence(), shiftsInformations.shiftConsequence.shift)) {
						Logs.close_log();
						Logs.close_log();
						Logs.close_log();
						return false;
					}
					//
					Logs.close_log();
				}
				//else if it didn't work
				else {
					Logs.log("the shift didn't work so we try to remove the cl");
					/*
					 * here we need to test if the "back-shift" is possible first lol
					 * because there will indeed be cases when multiple shifts are combined, where a back-shift is not possible anymore
					 * and it's useless to test it only at the end because even at the end it can be same problem and would be too complex
					 * 
					 * so simply if it doesn't work we return false and say it cannot work
					 * 
					 * no need to do further deletions or anything, this will already be handled by the compounding algorithm
					 */
					//if shift is 0 no need to backshift (this happens when we are on a confirmation only in the future)
					if(cc.getShiftConsequence() != 0) {
						List list_consequence = cc.getListConsequence();
						int id_element_start = comparing.get(cc.getConsequence()).getElement_pointed();
						ShiftResult shift_consequence_result = list_consequence.shift(id_element_start, -cc.getShiftConsequence());
						//
						if(!shift_consequence_result.txt.equals("")) {
							Logs.log("backshift worked so we remove change and do a recursion again");
							/*
							 * then we have to remove this CL
							 * and also change the importancepair corresponding in the consciousness
							 * and the element of the comparing
							 */
							//we apply the change before doing the recursion as the recursion won't do it (like above)
							removeChange(cc, shift_consequence_result);
							iterator.remove();
							/*
							 * else change the shift of its consequence by applying recursively again this new shift
							 * but by removing it this time, as we remove the CL
							 * 
							 * and check recursively if this is possible
							 */
							if(!recursiveApplication(cc.getConsequence(), -cc.getShiftConsequence())) {
								Logs.close_log();
								Logs.close_log();
								Logs.close_log();
								Logs.close_log();
								return false;
							}
							//
							Logs.close_log();
						}
						else {
							Logs.log("backshift didn't work");
							Logs.close_log();
							Logs.close_log();
							Logs.close_log();
							Logs.close_log();
							return false;
						}
					}
					//so if the cl was just a confirmation of the future then we just remove it like that
					else {
						Logs.log("cl was just a confirmation so we can just remove it like that");
						//
						iterator.remove();
						//
						Logs.close_log();
					}
					//
					Logs.close_log();
				}
				//
				Logs.close_log();
			}
		}
		//
		Logs.close_log();
		return true;
	}
	
	/*
	 * here this is like the opposite of applyChange
	 * and it happens when we have to remove a CL
	 */
	private void removeChange(CauseConsequence cc, ShiftResult shiftConsequence) {
		comparing.get(cc.getConsequence()).setContent(shiftConsequence.txt);
		comparing.get(cc.getConsequence()).setElement_pointed(shiftConsequence.id);
		//also update in consciousness importancePairs list
		consciousness.addMotionAmplitudePair(cc.getConsequence(), -cc.getMotionAmplitudeConsequence());
	}
	
	private void applyChange(CauseConsequence cc, ShiftsInformations shiftsInformations) {
		Logs.log("we apply the change");
		/*
		 * then we have to change the element of theconsequence and all their informations
		 * we don't change the cause as it has already been done as it was the consequence of another cause first
		 * 
		 * we don't need to change ensemble_pointed
		 * as it is only used for defaultreflexion
		 * however if we're here that means we have a cause already so the defaultreflexion won't trigger on this pair anw
		 */
		double emotional_impact = ApplyCL.calculateMotionAmplitude(consciousness, cc.getConsequence(), shiftsInformations.shiftConsequence.txt);
		comparing.get(cc.getConsequence()).setContent(shiftsInformations.shiftConsequence.txt);
		comparing.get(cc.getConsequence()).setElement_pointed(shiftsInformations.shiftConsequence.id);
		//we also have to change shiftcause & shiftconsequence of the CL by adding the shift to the existing shiftcause & shiftconsequence
		cc.setShiftCause(cc.getShiftCause()+shiftsInformations.shiftCause.shift);
		cc.setShiftConsequence(cc.getShiftConsequence()+shiftsInformations.shiftConsequence.shift);
		//and also update the emotionalImpact it has by removing old element importance and adding new element importance
		cc.setMotionAmplitudeConsequence(
				cc.getMotionAmplitudeConsequence()
				+emotional_impact);
		//also update in consciousness importancePairs list
		consciousness.addMotionAmplitudePair(cc.getConsequence(), emotional_impact);
		//
		Logs.close_log();
	}
	
	private ShiftsInformations applyShift(CauseConsequence cc, int shift_cause) {
		//we try to shift the cause with the given shift both in the cause and consequence
		ShiftResult shiftResultCause = cc.getListCause().shift(comparing.get(cc.getCause()).getElement_pointed(), shift_cause);
		//shifting consequence if shifting cause worked
		int shift_consequence = 0;
		/*
		 * if shifting cause worked
		 * 
		 * note that at the first loop it will always worked bcz we already tested this one in applyCL
		 */
		if(!shiftResultCause.txt.equals("")) {
			//we calculate shift of consequence with the CL
			String ratio = "x * "+cc.getCl().getRatio();
			double result = RatioFunction.executeFunctionFromString(ratio, shift_cause);
			boolean shift_is_int = (result == Math.floor(result));
			ShiftResult shiftResultConsequence;
			//if it is possible
			if(shift_is_int) {
				shift_consequence = (int)result;
				//we test if it can be shifted in the list of the consequence
				/*
				 * here list consequence family is same ad family_pointed of the comparing consequence element
				 * that's why we can do that
				 * else this is an exception
				 */
				notRightListException(comparing.get(cc.getConsequence()).getList_pointed(), cc.getListConsequence().getId());
				shiftResultConsequence = 
						cc.getListConsequence().shift(
							comparing.get(
								cc.getConsequence()
							).getElement_pointed(), 
							shift_consequence
						);
				//
				if(!shiftResultConsequence.txt.equals("")) {
					Logs.log("shift_consequence txt: "+shiftResultConsequence.txt);
					Logs.close_log();
					//
					return new ShiftsInformations(shiftResultCause, shiftResultConsequence);
				}
			}
		}
		return null;
	}
	
	/*
	 * 
	 */

	private void notRightListException(int list_pointed, int list) {
		try {
			if(list_pointed != list) throw new NotRightListException();
		}
		catch(NotRightListException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	public Consciousness getConsciousness() {
		return consciousness;
	}

	public void setConsciousness(Consciousness consciousness) {
		this.consciousness = consciousness;
	}
	
	public ApplyCL getApplyCL() {
		return applyCL;
	}

	public void setApplyCL(ApplyCL applyCL) {
		this.applyCL = applyCL;
	}

	public boolean getWorked() {
		return worked;
	}

	public void setWorked(boolean worked) {
		this.worked = worked;
	}
	
	/*
	 * 
	 */

	private class ShiftsInformations {
		
		public ShiftResult shiftCause;
		public ShiftResult shiftConsequence;
		
		public ShiftsInformations(ShiftResult shiftCause, ShiftResult shiftConsequence) {
			//
			this.shiftCause = shiftCause;
			this.shiftConsequence = shiftConsequence;
		}
		
	}
	
}
