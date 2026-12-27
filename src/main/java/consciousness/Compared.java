package consciousness;

import consciousness.tools.EnsembleComparison;
import db.structure.Ensemble;
import db.structure.Path;
import logs.Logs;

public class Compared extends EnsembleComparison {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private Path pathInit; //here it will just be a buffer variable, it will stay static and won't have impact on the compared (we'll make a copy on it for that)
	//
	private int startComparison = 0; //variable to know where to begin the comparison on the pathInitCompared

	public Compared() {
		
	}
	
	/*public Compared(String content) {
		this.content = content;
	}*/
	
	/*
	 * note also that here we don't need to know which element belongs to which ensemble
	 * we already have those infos in the Path variable
	 * and we will need to use it only at the time of register
	 * 
	 * note that here we don't need to init the compared with the pathInit yet
	 * because it will be made naturally in the ComparisonToEnsemble algorithm
	 * giving that now we just clear everything before doing this algorithm
	 * so anyway we don't need to init anything with the path here or anywhere
	 */
	public Compared(Path pathInit) {
		Logs.log("Initializing the path");
		//
		this.pathInit = pathInit;
		//note that it can be null if the magnetization failed
		if(this.pathInit != null) this.pathInit.init();
		//
		Logs.close_log();
	}

	public Compared(Ensemble ensemble) {
		super(ensemble);
	}

	public Path getPathInit() {
		return pathInit;
	}

	public void setPathInit(Path pathInit) {
		this.pathInit = pathInit;
	}

	public int getStartComparison() {
		return startComparison;
	}

	public void setStartComparison(int startComparison) {
		this.startComparison = startComparison;
	}
	
}
