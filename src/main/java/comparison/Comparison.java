package comparison;

import consciousness.Compared;
import consciousness.Comparing;
import consciousness.Consciousness;
import db.structure.Path;
import logs.Logs;

public class Comparison {
	
	// Define the texts to compare
    private String comparing;
    private String compared;
    //..D + ..C + positions de la comparaison
    private DiffsNPos diffs_n_pos;
    //variables for adding a diff later if we don't start comparison from 0 in the compares
    private int startCompared = 0;
    private String beforeStringCompared;
    
    /*
     * for testing
     */
    
    public static void main(String[] args) {
    	example2();
    }
    
    private static void example2() {
    	Consciousness c = new Consciousness();
    	c.setComparing(new Comparing("xc"));
    	c.setCompared(new Compared());
    	c.getCompared().setPathInit(new Path());
    	c.getCompared().getPathInit().setTxt("eeaxrc");
    	c.getComparing().setPresentCursor(c.getComparing().getContent().length()-1);
    	c.getCompared().setStartComparison(2);
    	Comparison comparison = new Comparison(c);
    	comparison.start();
    }
    
    @SuppressWarnings("unused")
	private static void example1() {
    	Comparison comparison = new Comparison("eexcy", "xrc");
		comparison.start();
    }
    
    /*
     * 
     */

	public Comparison (Consciousness consciousness) {
		//we get the comparing until the present
		this.comparing = consciousness.getComparing().getContent().substring(0, consciousness.getComparing().getPresentCursor()+1);
		//we get the compared's path from the place we match in the magnetization
		this.compared = (consciousness.getCompared().getPathInit() == null) ? "" : consciousness.getCompared().getPathInit().getTxt().substring(consciousness.getCompared().getStartComparison());
		//we set this for adding later a diff.INSERT if we don't begin at the beginning of the compared path exactly
		this.startCompared = consciousness.getCompared().getStartComparison();
		this.beforeStringCompared = (consciousness.getCompared().getPathInit() == null) ? "" : consciousness.getCompared().getPathInit().getTxt().substring(0, consciousness.getCompared().getStartComparison());
	}

	public Comparison (String comparing, String compared) {
		this.comparing = comparing;
		this.compared = compared;
	}

	/*
	 * IMPORTANT NOTE: we deactivated the diff_cleanupSemanticLossless function in DiffMatchPatch
	 * because we don't base our comparisons on words but characters
	 * so this note is a reminder just in case it causes problems in the future or if we want to do otherwise with the inputs
	 */
	public void start() {
		Logs.log("doing textual comparison...");
		// Set up the diff match patch
		DiffMatchPatch dmp = new DiffMatchPatch();
		// Compute the differences between the texts adding the positions of it
		diffs_n_pos = new DiffsNPos(dmp.diff_main(comparing, compared));
		/*
		 * we add a diff manually if we didn't start from 0
		 * because we don't always extend to the end of the path, and we were doing it then we would never separate ensembles, this is impossible
		 * (cf. init functions in consciousness and subconsciousness)
		 */
		add_first_diff();
		//we compute the positions
		diffs_n_pos.find_pos();
		/*
		 * we transform the end of the comparison into a DIFFERENCE
		 * 	if it ends with a (SUPPRESSION+)EQUIVALENCE(+SUPPRESSION) (even if the EQUIVALENCE is of more than one character)
		 * 	(if it ends by a DIFFERENCE already then no need to do anything)
		 * the goal here is to give a chance to the future and transform the last new_unpredicted carac into a DIFFERENCE
		 * 	so that later in the magnetization algorithm we give it a chance to fill in the lacks
		 * 	and make it important for the emotional impact in the prioritization
		 * 
		 * note that we do it after the diff_n_pos because before it DIFFERENCES are not yet computed
		 */
		//print the logs of the comparison
		print_logs_comparison();
		//
		Logs.close_log();
	}

	private void add_first_diff() {
		if(startCompared != 0) {
        	Logs.log("adding a diff because start compared="+this.startCompared+", string: "+this.beforeStringCompared);
        	//
        	diffs_n_pos.add_diff(DiffMatchPatch.Operation.INSERT, beforeStringCompared, 0);
        	//
        	Logs.close_log();
        }
	}

	//print the logs of the comparison
	private void print_logs_comparison() {
		// Print the differences
        String affichage_comparing = "";
        String affichage_compared = "";
        
        for (int i=0; i<diffs_n_pos.getStrings_compared().size(); i++) {
            affichage_comparing += "-" + diffs_n_pos.getPositions_comparing().get(i)+ "-" + diffs_n_pos.getStrings_comparing().get(i);
            affichage_compared += "-" + diffs_n_pos.getPositions_compared().get(i)+ "-" + diffs_n_pos.getStrings_compared().get(i);
        }
        //
        Logs.log(affichage_comparing);
        Logs.close_log();
        Logs.log(affichage_compared);
        Logs.close_log();
	}
	
	public DiffsNPos getDiffsNPos() {
		return this.diffs_n_pos;
	}
	
}
