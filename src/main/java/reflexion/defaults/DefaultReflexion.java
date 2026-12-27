package reflexion.defaults;

import consciousness.Consciousness;
import db.structure.CL;
import db.structure.Ensemble;
import logs.Logs;
import main.Main;
import reflexion.tools.CauseConsequence;
import tools.ComputeImportance;
import tools.PairType;
import tools.ReduceFraction;

public class DefaultReflexion {

	private Consciousness consciousness;
	
	public DefaultReflexion(Consciousness consciousness) {
		this.consciousness = consciousness;
	}

	/*
	 * so here we're always at the end of a reflexion
	 * and we have to fulfill everything missing
	 * with default reflexion
	 * 
	 * also note that here in this defaultreflexion algorithm nothing can be shifted
	 * we only compute CLs based on what is present in the reflexion already
	 * 
	 * don't forget here that in the previous subconscious phase we might have put implicit CL but didn't apply is as it but as explicit
	 * because we don't compute implicits in subconscious phase
	 * so here when we do the default reflexion again we'll have to check if the implicit CLs have been applied or not
	 * 
	 * also for testing purpose we could do the implicit reflexions even if in subconscious just for that jaycee can evolve easily and faster
	 * it would be like removing it's free will/emotions and etc, but for us as a user it will be easier
	 * 
	 * note that isShiftedPair() takes into account shifts that have made us come back on an equivalence
	 */
	public void start() {
		Logs.log("we start a default reflexion");
		//for each consequence
		for(int i=0; i<consciousness.getComparing().size(); i++) {
			//if no cause has been found for this one
			if(PairType.isShiftedPair(consciousness, i) &&
					!consciousness.containsShiftedCause(i)) {
				//then we take the closest cause on left in time and choose it for creating the CL
				for(int j=i-1; j>=0; j--) {
					if(PairType.isShiftedPair(consciousness, j)) {
						/*
						 * now we create the CL associated
						 * no need to test if the CL work or not 
						 * since here it is passive CLs
						 * meaning that no shift will happen
						 * so it will always work
						 */
						createCL(j, i);
						break;
					}
				}
			}
		}
		//
		Logs.close_log();
	}
	
	private void createCL(int cause, int consequence) {
		Logs.log("we create a CL for the couple cause-consequence: "+cause+","+consequence);
		/*
		 * we create the CL
		 * 
		 * note that emotional impact is 0 because default reflexion is passive anw, it doesn't shift anything
		 * 
		 * note that family_cause and family_consequence can be equal to -1 if new ones
		 * but it's not a problem, we'll change it in the register algorithm
		 */
		CL cl = new CL();
		cl.setList_cause(consciousness.getComparing().get(cause).getList());
		cl.setList_consequence(consciousness.getComparing().get(consequence).getList());
		CauseConsequence cc = new CauseConsequence(consciousness, cause, consequence, cl);
		//create function based on it
		String ratio = "";
		//if implicit
		if(isImplicit(cause, consequence)) {
			Logs.log("we're on an implicit so we try to create an implicit ratio, ensemble_pointed: "+consciousness.getComparing().get(cause).getEnsemble_pointed());
			//we launch an implicit reflexion on it and get the ratio back as a string
			ratio = createImplicit(cause, consequence);
			//if didn't work we create explicit below
			Logs.close_log();
		}
		/*
		 * if not implicit or if it didn't work as an implicit then we try to create an explicit
		 * will work if cause & consequence are on the same family (seen in the function)
		 */
		if(ratio.equals("")) {
			Logs.log("we have to create an explicit");
			//
			ratio = createExplicit(cc.getShiftCause(), cc.getShiftConsequence());
			//
			Logs.close_log();
		}
		//
		Logs.log("ratio: "+ratio+", shift_cause: "+cc.getShiftCause()+", shift_consequence: "+cc.getShiftConsequence());
		Logs.close_log();
		//we change what we just computed
		cl.setRatio(ratio);
		//we capitalize on existing cl if there is (the most probable one) and if we can (lists != -1)
		if(cl.getList_cause() != -1 && cl.getList_consequence() != -1) {
			CL cl_tmp = Main.operations.getCL(cl.getList_cause(), cl.getList_consequence(), cl.getRatio());
			if(cl_tmp != null) {
				cc.setCl(cl_tmp);
				cc.setProbability(ComputeImportance.calculateImportance(cl_tmp.getCharges()));
			}
		}
		/*
		 * we put it in the list of CL of this cause-consequence couple
		 * and throw exceptions if already other causes here because it shouldn't be possible
		 */
		consciousness.getAllCLs().add(cc);
		//
		Logs.close_log();
	}

	private String createImplicit(int cause, int consequence) {
		//we get onto this implicit ensemble
		int idEnsemble = consciousness.getComparing().get(consequence).getEnsemble_pointed();
		Ensemble ensemble = Main.operations.getEnsemble(idEnsemble);
		//we search for the corresponding causes and consequences indices in this implicit ensemble
		int cause_ensemble = -1;
		int consequence_ensemble = -1;
		for(int i=0; i<ensemble.size(); i++) {
			if(ensemble.get(i).getId() == consciousness.getComparing().get(cause).getElement_pointed()) cause_ensemble = i;
			if(ensemble.get(i).getId() == consciousness.getComparing().get(consequence).getElement_pointed()) consequence_ensemble = i;
		}
		//if the cause is after the consequence then it's useless to do anything, it doesn't work
		if(cause_ensemble >= consequence_ensemble) return "";
		//we compute the ratio recursively for this implicit CL
		ImplicitDefaultReflexion implicitReflexion = new ImplicitDefaultReflexion(ensemble, cause_ensemble, consequence_ensemble);
		implicitReflexion.start();
		//
		if(implicitReflexion.getRatio().equals("")) return "";
		else return "( "+implicitReflexion.getRatio()+" )";
	}
	
	/*
	 * the fact that a shift is negative or not is handled by the painless script in the query
	 */
	private String createExplicit(int shift_cause, int shift_consequence) {
		//we take the smallest form of the fraction so for later use it's optimized
		int[] reduced_fraction = ReduceFraction.reduceFraction(shift_consequence, shift_cause);
		//
		return "( "+reduced_fraction[0]+" / "+reduced_fraction[1]+" )";
	}

	/*
	 * we test only when they're on same family for both cause and consequence and don't try to search for anything else
	 * forcing magnetizations somewhere else in list doesn't make much sense
	 * would be like working for jaycee
	 * we cannot magnetize on something unless it is done naturally
	 * 
	 * also no need to test if samefamily cause consequence because done before
	 * 
	 * and no need to test if elements pointed are different or in right order because done after$
	 * 
	 * no need to test if ensemble_pointed == -1 because if we're here that means we're on a shift already (in the past)
	 * so it has been magnetized for sure
	 * and we already tested if it has been shifted+magnetized in PairType.isshiftedpair()
	 */
	private boolean isImplicit(int cause, int consequence) {
		return (consciousness.getComparing().get(cause).getEnsemble_pointed() == consciousness.getComparing().get(consequence).getEnsemble_pointed());
	}
	
}
