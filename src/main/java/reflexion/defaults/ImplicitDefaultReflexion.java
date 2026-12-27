package reflexion.defaults;

import java.util.ArrayList;

import db.structure.CL;
import db.structure.Ensemble;
import logs.Logs;
import main.Main;
import reflexion.tools.CauseConsequence;

public class ImplicitDefaultReflexion {
	
	private Ensemble ensemble;
	private ArrayList<CauseConsequence> allCLs;
	private int cause_initial;
	private int consequence;
	private String ratio = "";

	/*
	 * we don't need shift_cause and whif_consequence in this algorithm 
	 * bcz we use existing ratios we don't create any
	 */
	public ImplicitDefaultReflexion(Ensemble ensemble, int cause_initial, int consequence) {
		this.ensemble = ensemble;
		this.cause_initial = cause_initial;
		this.consequence = consequence;
		//we retrieve all CLs needed for this implicit ensemble
		this.allCLs = getAllCLs();
	}
	
	public void start() {
		Logs.log("we start an implicit reflexion: initial cause-consequence: "+cause_initial+","+consequence);
		//
		ratio = recursiveReflexion(cause_initial);
		//
		Logs.close_log();
	}
	
	private String recursiveReflexion(int cause) {
		Logs.log("recursion on cause: "+cause);
		//
		String ratio_tmp = "";
		/*
		 * we apply recursively all the CL that our shift is the cause of
		 * 
		 * note that we don't need to apply any CL since nothing has to be shifted here
		 * it's only passive retrieving of existing CL in this ensemble
		 * 
		 * and we don't need to do any recursion on other implicit ensembles
		 * 	since they are already integrated with a complete function
		 * 	so we just have to reuse it
		 * 
		 * note also that we only compute the consequences not the causes of our shift
		 */
		for(CauseConsequence cc : allCLs) {
			//for each shifted consequence of this cause
			if(cc.getCause() == cause) {
				Logs.log("we have one CL on this cause");
				//if it hits our targeted consequence
				if(cc.getConsequence() == consequence) {
					Logs.log("it hits our final consequence, ratio_tmp: "+ratio_tmp);
					/*
					 * then add to the equation all the concatenated shifts and we stop here for this loop
					 * ratio += " + r" if ratio null/empty (we add "+" if ratio not empty)
					 */
					ratio_tmp = ratio_tmp + 
							((ratio_tmp.equals("")) ? "" : " + ") + 
							cc.getCl().getRatio();
					//
					Logs.log("new ratio: "+ratio_tmp);
					Logs.close_log();
					Logs.close_log();
				}
				/*
				 * else if it hits a consequence before our targeted consequence
				 */
				else {
					Logs.log("it doesn't hit our final consequence: "+cc.getConsequence()+", so we have to do a recursion - ratio_tmp: "+ratio_tmp);
					/*
					 * we do a recursion to apply all its causes recursively
					 * ratio += " + r * recursion" IF recursion != ""
					 */
					String ratio_recursif = recursiveReflexion(cc.getConsequence());
					if(!ratio_recursif.equals("")) {
						Logs.log("recursion worked, so we add the ratio of this cl + the one of the recursion: "+ratio_recursif);
						//
						ratio_tmp = ratio_tmp + 
								((ratio_tmp.equals("")) ? "" : " + ") + 
								cc.getCl().getRatio() + 
								" * " + 
								ratio_recursif;
						//
						Logs.close_log();
					}
					//
					Logs.log("new ratio: "+ratio_tmp);
					Logs.close_log();
					Logs.close_log();
				}
				//
				Logs.close_log();
			}
		}
		//
		Logs.close_log();
		/*
		 * or if it has no CL to apply anymore
		 * we return "" bcz we only care about what impacts our target, 
		 * no matter how much shifts the rest of the elements, it's all ratios so it will stay proportional
		 */
		return ratio_tmp;
	}
	
	/*
	 * 
	 */
	
	private ArrayList<CauseConsequence> getAllCLs() {
		ArrayList<CauseConsequence> allCLs = new ArrayList<CauseConsequence>();
		//
		for(int i=cause_initial; i<=consequence; i++) {
			int family_cause = ensemble.get(i).getList();
			for(int j=i+1; j<=consequence; j++) {
				int family_consequence = ensemble.get(j).getList();
				//here the cls will already be sorted by the query
				CL cl = Main.operations.getCL(family_cause, family_consequence);
				if(cl != null) {
					allCLs.add(new CauseConsequence(i, j, cl));
				}
			}
		}
		//
		return allCLs;
	}

	/*
	 * 
	 */
	
	public String getRatio() {
		return ratio;
	}

	public void setRatio(String ratio) {
		this.ratio = ratio;
	}
	
}
