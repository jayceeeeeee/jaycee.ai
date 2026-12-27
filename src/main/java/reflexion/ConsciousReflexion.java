package reflexion;

import java.util.ArrayList;
import java.util.Iterator;

import consciousness.Consciousness;
import logs.Logs;
import reflexion.application.ApplyCL;
import reflexion.tools.CauseConsequence;
import tools.ComputeImportance;
import tools.CopyObjects;
import tools.PairType;

public class ConsciousReflexion {
	
	private Reflexion reflexion;
	private enum Decision {
		FINISHED,
		RESET,
		CONTINUE
	}
	/*
	 * for ease of use
	 */
	private ArrayList<CauseConsequence> allCLs;
	private Consciousness consciousness;
	private boolean changed = false;
	/*
	 * 
	 */
	private Iterator<CauseConsequence> iterator;

	public ConsciousReflexion(Reflexion reflexion) {
		this.reflexion = reflexion;
		this.allCLs = reflexion.getAllCLs();
		this.consciousness = reflexion.getConsciousness();
	}
	
	public void start() {
		Logs.log("starting conscious reflexion");
		/*
		 * here cls are already sorted by probability since subconsciousreflexion
		 * this will be useful when a consequence has multiple causes
		 * then it will be sorted first by importance and then naturally by probability
		 */
		this.allCLs = sortAllCLsByImportance();
		applyExistingCLsByConsciouslyCompounding();
		//
		Logs.close_log();
	}

	/*
	 * here we start the conscious reflexion without the Defaultreflexion applied on it yet
	 * otherwise it will create weird behaviors of shifting back what has not been shifted because CL exists already
	 * but in reality they're not existing bcz they just were added right now by default
	 * and also since we only need to conclude at the end
	 * (because default CL don't bring or remove any emotionalImportance, or Probability)
	 * then it's ok to do it like that
	 * we don't need defaultreflexion at any point on the reflexion except at the end
	 * simply because it doesn't shift/reflect on anything
	 * 
	 * we don't need to sort first by future but we'll only applycl in the future
	 * as changing cl in the past won't have any impact
	 * and whatever we do we'll never delete the CLs already confirmed by the subconsciousreflexion in the past anyway
	 */
	public void applyExistingCLsByConsciouslyCompounding() {
		/*
		 * for each cl
		 * for which the cause is shifted
		 * and for which the consequence is in the future (shiftable)
		 * (ordered already by emotional importance of the consequences)
		 */
		iterator = allCLs.iterator();
		while (iterator.hasNext()) {
			CauseConsequence cc = iterator.next();
			//
			if(changeIsPossible(cc)) {
				Logs.log("change is possible for this key: "+cc.getKey());
				/*
				 * as long as we're over T in general importance
				 * and that this consequence is still the most prioritary one
				 * we try to apply the most probable CL of this cause-consequence if not already done
				 * and if it doesn't change anything or doens't change the priority we try to freeze
				 */
				if(shiftOrFreeze(cc) == Decision.FINISHED) return;
				/*
				 * if we're here that means we still didn't solve T
				 * 
				 * so if we are at the last iteration of the allCLs
				 * and we at least had a change on the reflexion
				 */
				resetOnCompounding();
				//
				Logs.close_log();
			}
		}
	}

	private void resetOnCompounding() {
		if(!iterator.hasNext() && changed) {
			Logs.log("we finished checking all cause-consequence but still not sovled T but we have made changes, so we can try again by reinitializing the loop");
			/*
			 * then reset the processus of compounding reflexion
			 * by reseting the iterator of allcls
			 */
			changed = false;
			iterator = allCLs.iterator();
			//else we don't reset so the conscious reflexion ends
			//
			Logs.close_log();
		}
	}

	private Decision shiftOrFreeze(CauseConsequence cc) {
		ApplyCL applyCL; 
		//
		Logs.log("we try to apply cl of this list of id: "+cc.getCl().getId()+", and of importance: "+cc.getProbability());
		/*
		 * we apply the CL
		 * note that here we'll never apply unshifted cl, 
		 * 	so if it worked it will always have changed set to true
		 * 
		 * also this algorithm won't do anything if there is already a cl on this cause-consequence
		 * as it should be the same cl because we only take the most probable one for each c-c
		 */
		applyCL = new ApplyCL(cc, consciousness, false);
		applyCL.start();
		if(!changed) changed = applyCL.getChanged();
		//
		Decision decision = decideWhatToDo(applyCL, cc);
		//if we still didn't solve T, we try to freeze to see if it's better
		if(decision == Decision.CONTINUE) {
			Logs.log("we try to freeze now");
			Logs.close_log();
			//
			applyCL = new ApplyCL(new CauseConsequence(cc.getCause(), cc.getConsequence(), null), consciousness, false);
			applyCL.start();
			if(!changed) changed = applyCL.getChanged();
			//
			decision = decideWhatToDo(applyCL, cc);
		}
		//
		Logs.close_log();
		//
		return decision;
	}

	private Decision decideWhatToDo(ApplyCL applyCL, CauseConsequence cc) {
		//if we solved T then return and stop
		if(applyCL.getChanged() && Emotions.solved(consciousness)) {
			Logs.log("we solved T");
			Logs.close_log();
			//
			return Decision.FINISHED;
		}
		//else if it at least compounds (changes have already been committed)
		else if(applyCL.getChanged() && reOrderReflexion(cc)) {
			Logs.log("we changed priority");
			Logs.close_log();
			//
			return Decision.RESET;
		}
		//
		Logs.log("we have to continue");
		Logs.close_log();
		//
		return Decision.CONTINUE;
	}

	private boolean reOrderReflexion(CauseConsequence cc) {
		//we actualize the priority order of the cls
		ArrayList<CauseConsequence> allCLs_tmp = sortAllCLsByImportance();
		/*
		 * if still this one is the priority we continue the loop
		 * else we get out of the loop
		 */
		Iterator<CauseConsequence> iterator_tmp = allCLs_tmp.iterator();
		while (iterator_tmp.hasNext()) {
			CauseConsequence cc_tmp = iterator_tmp.next();
			if(changeIsPossible(cc)) {
				//then we reset the iterator of allcls
				if(!cc.equals(cc_tmp)) {
					Logs.log("the list has been reordered");
					Logs.close_log();
					//
					changed = false;
					allCLs = allCLs_tmp;
					iterator = allCLs.iterator();
					return true;
				}
				//else that means we have to go to other pairs, less prioritized ones, so we just continue looping on allcls
				//we return here as only the first priority is important for us
				else return false;
			}
		}
		return false;
	}

	private boolean changeIsPossible(CauseConsequence cc) {
		int iFirstElementInFuture = consciousness.getComparing().getIFirstElementAfterCursorStrict();
		//we update shifts as it can have change because of previous reflexions
		cc.updateShifts(consciousness);
		return (cc.getShiftCause() != 0 && 
				iFirstElementInFuture != -1 && 
				cc.getConsequence() >= iFirstElementInFuture);
	}

	/*
	 * we will filter future only AND on shifted pairs later
	 * 	as time can move during thread and also as pairs can shift during reflexion
	 * 	so we don't do it here
	 * we filter bcz if not shifted that means that changing CLs won't change anything
	 * 	so we have to wait for another CL to shift it recursively or maybe it will just not happen at all
	 * 
	 * also note that we don't use the importancePairs values of consciousness to get importance
	 * 	as it wouldn't make sense since we cannot shift compared 
	 * 	and also since we cannot know to which element the overlapping einit element was corresponding
	 * 	and if it was not overlapping then that means we inherited it in the compared already so it will be computed here, so all perfect
	 */
	private ArrayList<CauseConsequence> sortAllCLsByImportance() {
		ArrayList<CauseConsequence> sortedAllCLs = new ArrayList<CauseConsequence>();
		ArrayList<CauseConsequence> allCLs_tmp = CopyObjects.copyObjectAllCLs(allCLs);
		Iterator<CauseConsequence> iterator = allCLs_tmp.iterator();
		while (iterator.hasNext()) {
			CauseConsequence cc_max  = iterator.next();
			double importance_consequence_max = getImportanceConsequence(cc_max);
			//second loop
			Iterator<CauseConsequence> iterator_tmp = allCLs_tmp.iterator();
			//we next the first one to avoid duplicate with previous loop
			iterator_tmp.next();
			//we loop ad search for the max importance on consequences of CLs
			while (iterator_tmp.hasNext()) {
				CauseConsequence cc_tmp = iterator_tmp.next();
				double importance_consequence_tmp = getImportanceConsequence(cc_tmp);
				//testing condition
			    if(importance_consequence_tmp > importance_consequence_max) {
			    	cc_max = cc_tmp;
			    	importance_consequence_max = importance_consequence_tmp;
			    }
			}
			//we add it to new list and remove from old one and reset iterator
			sortedAllCLs.add(cc_max);
			allCLs_tmp.remove(cc_max);
		    iterator = allCLs_tmp.iterator();
		}
		//
		return sortedAllCLs;
	}
	
	private double getImportanceConsequence(CauseConsequence cc) {
	    return ComputeImportance.computeImportance(
				consciousness.getComparing().get(cc.getConsequence()), 
				consciousness.getCompared().get(cc.getConsequence()), 
				PairType.determinePair(consciousness, cc.getConsequence()), 
				false, 
				false);
	}
	
	/*
	 * 
	 */

	public Reflexion getReflexion() {
		return reflexion;
	}

	public void setReflexion(Reflexion reflexion) {
		this.reflexion = reflexion;
	}

	public ArrayList<CauseConsequence> getAllCLs() {
		return allCLs;
	}

	public void setAllCLs(ArrayList<CauseConsequence> allCLs) {
		this.allCLs = allCLs;
	}
	
}
