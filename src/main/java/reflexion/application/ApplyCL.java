package reflexion.application;

import consciousness.Consciousness;
import db.structure.Element;
import db.structure.List.ShiftResult;
import exceptions.DifferentCLonSameCCException;
import logs.Logs;
import reflexion.Emotions;
import reflexion.tools.CauseConsequence;
import reflexion.tools.RatioFunction;
import tools.ComputeImportance;
import tools.CopyObjects;
import tools.PairType;

public class ApplyCL {
	
	private CauseConsequence cc;
	private Consciousness consciousness;
	private boolean subconscious;
	private double initial_compounding;
	private boolean isOnPast;
	//to know if something changed, for conscious reflexion
	private boolean changed = false;
	/*
	 * for the goal of the application (add or remove for freeze or add with removing conflict)
	 */
	private boolean clAlreadyApplied = false;
	private boolean removingCL = false;
	/*
	 * for ease of use and avoid multiple queries
	 */
	private int shift_consequence;
	private ShiftResult shiftConsequenceResult;
	private double motionAmplitudeConsequence;

	/*
	 * so in this algorithm this is where the emotional/rational harmony will take place
	 * what I mean by that is that the compounding system (always searching for a better solution) will happen
	 * 	either based on the probability on CLs (charges of CLs) if we're in the subconscious phase
	 * 	or based on the global emotional impact of the consciousness (charges of elements) compared to T if we're in the conscious phase
	 * so as we can see emotions and reason perfectly complete each other and relay each other for solving a problem here
	 * 
	 * if we want to apply a cl but there's already one, then we delete the existing one to begin
	 * 	by backshifting its consequence (shift_consequence_conflict)
	 * if cl == null, then that means we want to remove the existing one if existing
	 */
	public ApplyCL(
			CauseConsequence cc, 
			Consciousness consciousness, 
			boolean subconscious) {
		/*
		 * we first have to know if we're adding a CL or removing one
		 * as when cl == null means we want to remove the current one if there is
		 * (so we'll backshift + remove when commiting change)
		 */
		this.consciousness = consciousness;
		this.cc = cc;
		this.subconscious = subconscious;
		this.initial_compounding = (subconscious) ? consciousness.getTotalProbability() : consciousness.getMotionAmplitude();
		this.isOnPast = isOnPast();
		initGoal(cc);
	}

	/*
	 * we don't need to differentiate explicit and implicit since they are both just mathematical functions
	 * 
	 * no need to test if shifts are on same family, has already been done in the Reflexion.java algorithm
	 * 
	 * note that here every condition concerning the past will only be useful for subconscious phase
	 * as in the conscious phase we won't shift the past or use it in any way as it is useless to change emotional impacts
	 */
	public void start() {
		Logs.log("we apply the CL");
		//we first check if it's not already applied and if we have a goal at least
		if(goalIsValid()) {
			Logs.log("goal is valid, id: "+cc.getCl().getId());
			/*
			 * we test first if 
			 * 	consequence is on future, so then everything is possible
			 * 	OR if consequence is on past and doesn't have a SHIFTED cause assigned already as it is shifted
			 * 		as we don't do combinations of shifts in the past, only confirmations of either one shifted cause or multiple non-shifted causes
			 * 	OR if consequence is in past but not shifted and cause as well, so it is just a confirmation too
			 * 		and in that case combinations are possible as it is a combination of no shift
			 * 
			 * in conscious reflexion we'll always be in the future
			 * and with a shift_cause != 0
			 */
			if(clCanBeTested()) {
				Logs.log("cl can be tested");
				//we check first if the cl isn't just a passive confirmation of no shift (shift 0)
				if(cc.getShiftCause() != 0) {
					Logs.log("shift_cause != 0 so we can compute the cl");
					/*
					 * we get the ratio of the CL
					 * and we add "x * " to the string ratio
					 * 
					 * and we transform it into a computable function
					 * and compute it with the shift x of the cause
					 * 
					 * the result is the consequence shift
					 * 
					 * we test first if the shift is an integer otherwise it can't work, we don't do approximations here
					 * 
					 * and if so, we now have to see if the shift can happen in the list (family) pointed by the consequence
					 * and also if there are conflicts with others and in this case which one we choose to compound the most IF it compounds at all
					 * 	depending on if we're in the subconscious or conscious phase
					 * 
					 * this function will call shiftConsequence() itself and compounds() as well
					 */
					if(computeShiftConsequence()) {
						Logs.log("shift consequence has worked");
						//if this is not just a confirmation of a shift and we have to shift
						if(!isOnPast) {
							applyAndCommitIfCompounds();
						}
						//if just confirmed the past then just have to add the CL, as nothing is moving anyway
						else {
							/*
							 * we commit this cl and its associated cllist to the allCLs of the consciousness
							 * 
							 * we don't need to add any shift or emotionalimpact etc.
							 * as it won't ever be used by any algorithm as it is in the past
							 * and also as here the cl doesn't shift itself but only confirms
							 * so the emotional impact & shift has already been computed with the initial pair/shift anyway
							 */
							confirm();
							/*
							 * we don't care either about setting changed to true here
							 * this variable is only useful for conscious algorithm anw
							 * and moreover here nothing rly changes
							 */
						}
						Logs.close_log();
					}
					Logs.close_log();
				}
				/*
				 * if shift == 0
				 * then we just add the CL like nothing changed
				 */
				else {
					confirm();
				}
				Logs.close_log();
			}
			Logs.close_log();
		}
		Logs.close_log();
	}

	private boolean goalIsValid() {
		return (!clAlreadyApplied && cc.getCl() != null);
	}

	private boolean clCanBeTested() {
		return (!isOnPast || 
					(
						(!consciousness.containsShiftedCause(cc.getConsequence()) && cc.getShiftConsequence() != 0) || 
						(cc.getShiftCause() == 0 && cc.getShiftConsequence() == 0)
					)
				);
	}

	private boolean computeShiftConsequence() {
		String ratio = "x * "+cc.getCl().getRatio();
		double result = RatioFunction.executeFunctionFromString(ratio, cc.getShiftCause());
		boolean shift_is_int = (result == Math.floor(result));
		//testing shift on cause and consequence now
		if(shift_is_int) {
			Logs.log("shift is int, removing: "+removingCL+", isonpast: "+isOnPast);
			/*
			 * we convert it to an int
			 * 
			 * if we already have a cl applied on this cause-consequence
			 * (can happen in conscious reflexion)
			 * then we have to substract the shift consequence of this latter
			 * (returns 0 if nothing)
			 */
			shift_consequence = (((removingCL) ? -1 : 1)*(int)result);
			/*
			 * if we're in the past we have to start the shifting on the compared element as we have to confirm it, not add it
			 * and if we're in the future we have to start from comparing as combinations are possible
			 * even if at start it will inherit from the compared
			 */
			if(!isOnPast) shiftConsequenceResult = cc.getListConsequence().shift(consciousness.getComparing().get(cc.getConsequence()).getElement_pointed(), shift_consequence);
			else shiftConsequenceResult = cc.getListConsequence().shift(consciousness.getCompared().get(cc.getConsequence()).getElement_pointed(), shift_consequence);
			//
			Logs.log("shift_consequence txt: "+shiftConsequenceResult.txt);
			Logs.close_log();
			//if shift is applicable in the list
			if(!shiftConsequenceResult.txt.equals("") && 
					//and if shift is in the future OR in the past but confirmed
					(!isOnPast || 
						//we check confirmation not only on txt but also on id as duplicates can happen but we don't want that
						(shiftConsequenceResult.txt.equals(consciousness.getComparing().get(cc.getConsequence()).getContent())
						&& shiftConsequenceResult.id == consciousness.getComparing().get(cc.getConsequence()).getElement_pointed())
					)
				) {
				//
				Logs.close_log();
				Logs.close_log();
				return true;
			}
			//
			Logs.close_log();
		}
		return false;
	}

	private void applyAndCommitIfCompounds() {
		//we now try to apply it recursively on a copy of this consciousness (bcz a CL can change/remove another CL)
		RecursiveApplication recursiveApplication = new RecursiveApplication(this);
		recursiveApplication.start();
		/*
		 * if it worked (bcz sometimes shifts can be impossible)
		 * and that it compounds
		 */
		if(recursiveApplication.getWorked()) {
			Logs.log("the recursive application worked");
			//
			motionAmplitudeConsequence = calculateMotionAmplitude(consciousness, cc.getConsequence(), shiftConsequenceResult.txt);
			//
			if(Emotions.compounds(recursiveApplication.getConsciousness(), this)) {
				Logs.log("it compounds so we can commit the changes");
				/*
				 * then we commit the changes
				 * and add the CL we were applying
				 * 
				 * note that we cannot commit by changing just the value of consciousness
				 * as it wouldn't change it in Reflexion class, since it would create another pointer/address only here
				 */
				commitChanges(recursiveApplication);
				//
				Logs.close_log();
			}
			//
			Logs.close_log();
		}
	}

	public static double calculateMotionAmplitude(Consciousness consciousness, int indicePair, String newContent) {
		Element eComparing = consciousness.getComparing().get(indicePair);
		Element eCompared = consciousness.getCompared().get(indicePair);
		double currentPairImportance = ComputeImportance.computeImportance(
				eComparing, 
				eCompared, 
				PairType.determinePair(eComparing, eCompared), 
				true, 
				false);
		//
		Element new_eComparing = CopyObjects.copyObjectElement(eComparing);
		new_eComparing.setContent(newContent);
		double newPairImportance = ComputeImportance.computeImportance(
				new_eComparing, 
				eCompared, 
				PairType.determinePair(new_eComparing, eCompared), 
				true, 
				false);
		//
		return newPairImportance - currentPairImportance;
	}
	
	/*
	 * we commit everything we touched while doing the reflexion on a copy
	 * (cf. applyChange in RecursiveApplication + compounds() in Emotions where we compute total importance n probability)
	 */
	private void commitChanges(RecursiveApplication recursiveApplication) {
		Logs.log("we commit the changes");
		//
		Consciousness new_consciousness = recursiveApplication.getConsciousness();
		//commit all the recursive changes
		consciousness.setAllCLs(new_consciousness.getAllCLs());
		consciousness.setComparing(new_consciousness.getComparing());
		consciousness.setMotionAmplitudePairs(new_consciousness.getMotionAmplitudePairs());
		consciousness.getComparing().get(cc.getConsequence()).setContent(shiftConsequenceResult.txt);
		consciousness.getComparing().get(cc.getConsequence()).setElement_pointed(shiftConsequenceResult.id);
		consciousness.getComparing().actualize_content();
		consciousness.getComparing().actualize_positions();
		//if we're not here for removing the cl
		if(!removingCL) {
			//commit also the CL we were applying of course
			cc.setShiftConsequence(shift_consequence);
			//and also update the emotionalImpact it has by removing old element importance and adding new element importance
			cc.setMotionAmplitudeConsequence(
					cc.getMotionAmplitudeConsequence()
					+motionAmplitudeConsequence);
			//we commit this cc to the allCLs of the consciousness
			consciousness.getAllCLs().add(cc);
		}
		else {
			consciousness.getAllCLs().remove(cc);
		}
		//also update in consciousness importancePairs list
		consciousness.addMotionAmplitudePair(cc.getConsequence(), motionAmplitudeConsequence);
		//
		consciousness.computeTotalProbability();
		consciousness.computeMotionAmplitude();
		//say that we changed something
		changed = true;
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */

	private void confirm() {
		Logs.log("we just have to confirm the CL as shift is 0");
		//
		consciousness.getAllCLs().add(cc);
		consciousness.computeTotalProbability();
		//
		Logs.close_log();
	}
	
	/*
	 * for init
	 */

	private void initGoal(CauseConsequence cc) {
		/*
		 * we have to update the shifts as it is only updated in allcls of consciousness, but not of reflexion
		 * and it can have changed because of previous reflexion
		 */
		if(cc.getCl() != null) {
			checkIfAlreadyApplied();
		}
		else {
			findExistingCC();
			this.removingCL = true;
		}
	}

	/*
	 * note that this is impossible to have two different cls on same cause-consequence
	 * as we only retrieve the most probable from bdd
	 * so the allcls of consciousness will always correspond for the cl we apply to the allcls of Reflexion
	 */
	private void checkIfAlreadyApplied() {
		for(CauseConsequence cc : consciousness.getAllCLs()) {
			if(this.cc.equals(cc)) {
				clAlreadyApplied = (cc.getCl().getId() == cc.getCl().getId());
				if(!clAlreadyApplied) {
					try {
						throw new DifferentCLonSameCCException();
					}
					catch(DifferentCLonSameCCException e) {
						e.printStackTrace();
						System.exit(0);
					}
				}
				//
				Logs.log("cl already applied");
				Logs.close_log();
				//
				return;
			}
		}
	}
	
	private void findExistingCC() {
		for(CauseConsequence cc : consciousness.getAllCLs()) {
			//we test if shift is not 0 otherwise we don't care
			if(this.cc.equals(cc) && cc.getShiftConsequence() != 0) {
				this.cc = cc;
				return;
			}
		}
	}
	
	private boolean isOnPast() {
		int firstIfuture = consciousness.getComparing().getIFirstElementAfterCursorStrict();
		return (firstIfuture == -1 || cc.getConsequence() < firstIfuture);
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
	
	public boolean getSubconscious() {
		return subconscious;
	}
	
	public void setSubconscious(boolean subconscious) {
		this.subconscious = subconscious;
	}
	
	public int getShift_consequence() {
		return shift_consequence;
	}
	
	public void setShift_consequence(int shift_consequence) {
		this.shift_consequence = shift_consequence;
	}
	
	public double getInitial_compounding() {
		return initial_compounding;
	}
	
	public void setInitial_compounding(double initial_compounding) {
		this.initial_compounding = initial_compounding;
	}

	public boolean getChanged() {
		return changed;
	}

	public void setChanged(boolean changed) {
		this.changed = changed;
	}

	public double getMotionAmplitudeConsequence() {
		return motionAmplitudeConsequence;
	}

	public void setMotionAmplitudeConsequence(double motionAmplitudeConsequence) {
		this.motionAmplitudeConsequence = motionAmplitudeConsequence;
	}

	public CauseConsequence getCc() {
		return cc;
	}

	public void setCc(CauseConsequence cc) {
		this.cc = cc;
	}
	
}
