package reflexion;

import java.util.ArrayList;
import java.util.Iterator;

import consciousness.Consciousness;
import logs.Logs;
import reflexion.application.ApplyCL;
import reflexion.tools.CauseConsequence;
import tools.CopyObjects;

public class SubconciousReflexion {
	
	private Reflexion reflexion;
	private ArrayList<CauseConsequence> allCLs;
	/*
	 * for ease of use
	 */
	private Consciousness consciousness;
	
	public SubconciousReflexion(Reflexion reflexion) {
		this.reflexion = reflexion;
		this.allCLs = reflexion.getAllCLs();
		this.consciousness = reflexion.getConsciousness();
	}
	
	public void start() {
		Logs.log("starting subconscious reflexion");
		//
		this.allCLs = sortAllCLsByProbability();
		applyExistingCLsSubconsciously();
		//
		Logs.close_log();
	}
	
	private void applyExistingCLsSubconsciously() {
		Logs.log("applying the sorted CLs");
		/*
		 * we try to apply it
		 * don't forget that when the consequence is not in the future it cannot change
		 * so maybe it won't work just for this reason, but we'll take this in charge in a separate function
		 * 
		 * also note that in the subconscious phase we do not apply negative CLs (negative meaning negative probability)
		 * so if no positive CLs exist then don't do anything, otherwise that would mean we already are in the conscious phase
		 * it also means that if the applycl works here, we always compounds
		 * 
		 * note also that it is possible even for subconscious reflexion to have conflicts while applying
		 * the reason is that the most probable CLs on the different families can have change along time
		 * and also because depending on the cause shifts, then the consequence shifts might not work anymore
		 * 	but here we don't do a compounding algorithm, bcz it will be done in the consciousreflexion anw
		 * 	so here it is only rational compounding and that's it, then default reflexion added on it and we're good
		 * 
		 * here we have sorted already the CLs by probability (bcz subconscious phase)
		 * bcz sometimes one will make the other impossible to apply, 
		 * so need to be sorted even if we want to apply them all in this phase
		 * 
		 * we try only the most probable CL here in this phase
		 * note that here it is possible that by doing that we have to remove previous CLs 
		 * that we already applied before if we're not on the first reflexion
		 * in that case we'll have to do another default reasoning to complete it pbbly
		 */
		for(CauseConsequence cc : allCLs) {
			Logs.log("cl id: "+cc.getCl().getId()+", key: "+cc.getKey());
			//we apply only positive probability CLs
			if(cc.getProbability() > 0.0) {
				Logs.log("cl has positive probability");
				//we update shifts as it can have change because of previous reflexion
				cc.updateShifts(consciousness);
				//we apply it
				ApplyCL applyCL = new ApplyCL(cc, consciousness, true);
				applyCL.start();
				//
				Logs.close_log();
			}
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}
	
	/*
	 * not that here it is useless to sort the future first
	 * because here for subconscious algorithm we compounds through probability not emotional impact
	 */
	private ArrayList<CauseConsequence> sortAllCLsByProbability() {
		Logs.log("sorting the CLs by probability");
		//
		ArrayList<CauseConsequence> sortedAllCLs = new ArrayList<CauseConsequence>();
		ArrayList<CauseConsequence> allCLs_tmp = CopyObjects.copyObjectAllCLs(allCLs);
		Iterator<CauseConsequence> iterator = allCLs_tmp.iterator();
		while (iterator.hasNext()) {
			CauseConsequence cc_max = iterator.next();
			Iterator<CauseConsequence> iterator_tmp = allCLs_tmp.iterator();
			while (iterator_tmp.hasNext()) {
				CauseConsequence cc_tmp = iterator_tmp.next();
			    /*
			     * we calculate the probability with the charges of the cl
			     */
			    if(cc_tmp.getProbability() > cc_max.getProbability()) {
			    	cc_max = cc_tmp;
			    }
			}
			sortedAllCLs.add(cc_max);
			allCLs_tmp.remove(cc_max);
		    iterator = allCLs_tmp.iterator();
		}
		//
		Logs.close_log();
		//
		return sortedAllCLs;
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

	public Consciousness getConsciousness() {
		return consciousness;
	}

	public void setConsciousness(Consciousness consciousness) {
		this.consciousness = consciousness;
	}
	
}
