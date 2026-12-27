package consciousness;

import java.util.ArrayList;

import comparison.Comparison;
import consciousness.tools.ComparisonToEnsembles;
import consciousness.tools.CutConsciousness;
import db.structure.Element;
import db.structure.Ensemble;
import exceptions.NotSameSizeEnsembleException;
import exceptions.NotSameSizeImportancesException;
import logs.Logs;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import main.Main;
import reflexion.Reflexion;
import reflexion.tools.CauseConsequence;
import register.Register;
import tools.CopyObjects;

public class Consciousness {

	protected Comparing comparing = null;
	protected Compared compared = null;
	protected Subconsciousness subconsciousness = null;
	/*
	 * useful variables to calculate the emotional impact of the current consciousness/subconsciousness
	 */
	private double emotionalImpact = 0.0; //emotional impact
	private ArrayList<Double> emotionalImpactPairs = new ArrayList<Double>();
	//copy of previous loop to register if prioritizing subconsciousness
	protected Consciousness screenPrevious = null;
	/*
	 * for reflexion:
	 * 
	 * motionAmplitude acts like pairs of EmotionalImpact
	 * but this time not in absolute value, it's two different algorithms, even if the variable slook the same
	 * it is for conscious reflexion
	 * 
	 * and totalprobability is for subconscious reflexion
	 */
	private double motionAmplitude = 0.0;
	private ArrayList<Double> motionAmplitudePairs = new ArrayList<Double>();
	protected ArrayList<CauseConsequence> allCLs = new ArrayList<CauseConsequence>();
	protected double totalProbability = 0.0; //rational impact (==all CLs applied to the consciousness) - we set it to 0.0 but not good for testing when allcls is null so test allcls first to know the initial probability of this consciousness
	/*
	 * 
	 */
	
	public Consciousness() {
		
	}
	
	public Consciousness(String character) {
		init(character, Magnetization.Type.CONSCIOUS);
	}
	
	/*
	 * the subconscious boolean is here for the magnetization function
	 * which won't use the same script depending the case
	 * since we need extension and things like that when it is the first magnetization case (subconscious)
	 */
	protected void init(String character, Magnetization.Type type) {
		Logs.log("new "+type+" of one char:"+character);
		//
		comparing = new Comparing(character);
		//note that we use Main.consciousness because even for the subconsciousness we need the consciousness boosters
		compared = new Compared(Main.operations.magnetize(new Element(character), type, true, new BoostWords()).getPath());
		//compared = new Compared("m'appelle Ra. Je m'appelle Ra");
		//decide here where the comparison will start in the compared by locating the magnetization in it
		initComparisonStart();
		//init el of the initial comparing
		initElComparing();
		//
		Logs.close_log();
	}
	
	/*
	 * unlike in subconsciousness here we don't need to change content & present_cursor since no extension happens
	 */
	protected void initComparisonStart() {
		Logs.log("init comparison start, em: "+((compared.getPathInit() != null) ? compared.getPathInit().getEmTxt() : ""));
		//if we magnetized on something
		if(compared.getPathInit() != null) {
			//it won't ever be equal to -1 since we magnetize on em so it will always match
			compared.setStartComparison(compared.getPathInit().getElTxt().length()+compared.getPathInit().getEmTxt().indexOf(comparing.getContent()));
			//
			Logs.log("start: "+compared.getStartComparison());
			Logs.close_log();
		}
		//else we let compared.startcomparison to 0 (default)
		Logs.close_log();
	}

	/*
	 * if we're here that means we're creating a new consciousness after a completed preidiction
	 * and not after a prioritization
	 * so overlapping comparings are not possible here
	 * that's why we can just take the last id in the db
	 * 
	 * Note that elinit can be null if we magnetized on the first ensemble of the db ever
	 */
	protected void initElComparing() {
		Logs.log("init el comparing directly from db");
		//
		comparing.setEl(Main.operations.getEnsemble(Main.operations.getMaxEmId()));
		if(comparing.getEl() != null) {
			Logs.log("id el: "+comparing.getEl().getId()+", searching for elel");
			//we search if this el has an el (should always be the case unless it is the first ensemble of the db)
			Ensemble elel = comparing.getEl().findEl();
			if(elel != null) {
				comparing.setElel(elel);
				//
				Logs.log("id elel: "+comparing.getElel().getId());
				Logs.close_log();
			}
			//
			Logs.close_log();
		}
		Logs.close_log();
	}

	/*
	 * note that we do the comparison without the prediction here otherwise it makes no sense
	 */
	public void refresh() {
		Logs.log("Refresh...");
		/*
		 * we do a comparison on the subconsciousness (corresponding to the new unpredicted character)
		 * if we don't have subconsciousness yet because it's a new consciousness then nothing will happen for refreshSubconsciousness
		 */
		compareSubconsciousness();
		//we do a comparison on this to start the refresh of the consciousness
		compare();
		//once we have the two comparison we only have to prioritize one of them
		//this line won't be executed inside the subconsciousness either
		prioritize();
		/*
		 * and finally we can do the reflexion 
		 * (we do it after because a reflexion implies a potential threading so we need to do all of the other steps before)
		 */
		Reflexion reflexion = new Reflexion(this);
		reflexion.start();
		//
		Logs.close_log();
	}
	
	public void compare() {
		Logs.log("comparison...");
		/*
		 * for the comparison we use only strings so it's cleaner and if we have to change the algorithm we don't have problems with ensembles
		 * also note that we use the pathInit txt for the compared because we always compare on the initial path, not the compared of previous loop
		 * 
		 * comparison on the current consciousness (happens after an unprediction too)
		 * 
		 * also note that we cut a left part of the compared depending on the extension that has been done
		 * if no extension then we start at first match in the em of the path
		 * else we start at the start of the longest extension (cf. subconsciousness algorithm)
		 */
		Comparison comparison = new Comparison(this);
		comparison.start();
		//translate the comparison into a real ensemble with elements (equivalences and differences)
		ComparisonToEnsembles comparisonToEnsembles = new ComparisonToEnsembles(comparison, this);
		comparisonToEnsembles.start();
		//now we have to cut the compared (and therefore comparing on its future) on the right spots of the path to make it a clean ensemble
		CutConsciousness cutConsciousness = new CutConsciousness(this);
		cutConsciousness.start();
		//
		Logs.close_log();
	}
	
	private void compareSubconsciousness() {
		Logs.log("comparison subconsciousness...");
		/*
		 * we test if it is null or not first
		 * it can be the case when we just created a new consciousness after a terminated() in the Main
		 * otherwise there will always be a subconsciousness
		 */
		if(subconsciousness != null) {
			/*
			 * we exclude the case where subconsciousness has been magnetized to nothing
			 * we cannot prioritize something that didn't happen, makes no sense
			 */
			if(subconsciousness.getCompared().getPathInit() == null) {
				//
				Logs.log("no path magnetized for subconsciousness so we set subconsciousness back to null");
				Logs.close_log();
				//
				subconsciousness = null;
			}
			else {
				/*
				 * we don't set here the comparing to the old comparing but rather one the extension it had, but this job will be done
				 * 	in Subconsciousness post mangetization()
				 * so now we can compare the full extension on the magnetized compared and see how it extends and compare
				 */
				subconsciousness.refresh();
			}
		}
		//
		Logs.close_log();
	}
	
	public void prioritize() {
		/*
		 * subconsciousness can be null either if we are after a terminated and therefore in a new consciousness
		 * or if in the previous compareSubconsciousness function we set it to null already because there was nothing to process anyway
		 * 
		 * we remove also some overlapping impact if the new comparing has been extended on the present one
		 * 
		 * note that compromising is not choosing the best one with a simple substraction
		 * but it is choosing the best combination between the two
		 * note that no matter where we compromise the combination will be same value
		 * so we jsut have to test if before was better or not than combinating now with sub
		 * 
		 * and also we do >= and not only > because it's always better to diff something new
		 */
		if(subconsciousness != null) {
			double overlappingImpact = overlappingImpact();
			//
			Logs.log("Prioritize importances: cons: "+this.emotionalImpact+", cons-overlap+s: "+(this.emotionalImpact-overlappingImpact+this.subconsciousness.getEmotionalImpact())+", overlap: "+overlappingImpact+", subcons: "+this.subconsciousness.getEmotionalImpact());
			//
			if(this.emotionalImpact-overlappingImpact+this.subconsciousness.getEmotionalImpact() >= this.emotionalImpact) {
				//
				Logs.log("We change for the subconsciousness");
				Logs.close_log();
				//we terminate the consciousness and register the last loop before continuing this new one
				terminate(true);
				//we change the properties
				this.comparing = subconsciousness.getComparing();
				this.compared = subconsciousness.getCompared();
				this.emotionalImpact = subconsciousness.getEmotionalImpact();
				this.emotionalImpactPairs = subconsciousness.getEmotionalImpactPairs();
				//no need to change other properties only useful for reflexion that happens only later
			}
			//we set subconsciousness to null in both cases
			this.subconsciousness = null;
			//
			Logs.close_log();
		}
	}
	
	private double overlappingImpact() {
		Logs.log("we remove the overlapping impact, comparing_present: "+comparing.getPresentContent()+", sub_comparing_present: "+subconsciousness.getComparing().getPresentContent());
		//
		double result = 0.0;
		int beginningSubComparing = comparing.getPresentContent().length()-subconsciousness.getComparing().getPresentContent().length();
		//
		for(int i=comparing.size()-1; i >=0; i--) {
			if(comparing.get(i).getPosition()+comparing.get(i).getContent().length() > beginningSubComparing) {
				Logs.log("removing impact of this element: "+comparing.get(i).getContent()+", impact: "+emotionalImpactPairs.get(i));
				/*
				 * we don't do *2 to count it as a loss because it is not a loss
				 * as we do a combination and not a comparison of importance like before
				 */
				result += emotionalImpactPairs.get(i);
				//
				Logs.close_log();
			}
			else break;
		}
		//
		Logs.close_log();
		//
		return result;
	}

	/*
	 * decide if we move forward in both ensembles or only in the comparing
	 */
	public void move_forward() {
		Logs.log("moving forward");
		//
		comparing.move_forward();
		if(subconsciousness != null) subconsciousness.getComparing().move_forward();
		//
		Logs.log("Comparing cursor: "+comparing.getPresentCursor()+", length: "+comparing.getContent().length());
		Logs.close_log();
		Logs.close_log();
	}
	
	public void add_unprediction(String character) {
		//we save the previous loop in case we have to register and stop the reflexion here
		screenPrevious = CopyObjects.copyObjectConsciousness(this);
		//we start a new consciousness+subconsciousness
		subconsciousness = new Subconsciousness(character);
		comparing.add_unprediction(character);
	}
	
	/*
	 * 
	 */
	
	public void computeEmotionalImpact() {
		emotionalImpact = 0.0;
		for(int i=0; i<emotionalImpactPairs.size(); i++) {
			emotionalImpact += emotionalImpactPairs.get(i);
		}
	}
	
	public void computeMotionAmplitude() {
		motionAmplitude = 0.0;
		for(int i=0; i<motionAmplitudePairs.size(); i++) {
			motionAmplitude += motionAmplitudePairs.get(i);
		}
	}
	
	public void addMotionAmplitudePair(int i, double importance) {
		motionAmplitudePairs.set(i, motionAmplitudePairs.get(i) + importance);
	}

	public void initMotionAmplitudePairs() {
		for(int i=0; i<comparing.size(); i++) {
			motionAmplitudePairs.add(0.0);
		}
	}
	
	public void computeTotalProbability() {
		totalProbability = 0.0;
		for(CauseConsequence cc : allCLs) {
			totalProbability += cc.getProbability();
		}
	}
	
	public void terminate(boolean fromPrioritization) {
		Register register = new Register((fromPrioritization) ? screenPrevious : this, subconsciousness);
		register.start();
	}
	
	/*
	 * 
	 */

	public void log() {
		Logs.log("Comparing: "+comparing.size()+" elements");
		Logs.log(comparing.get_logs_elements());
        Logs.close_log();
		Logs.close_log();
		Logs.log("Compared: "+compared.size()+" elements");
		Logs.log(compared.get_logs_elements());
        Logs.close_log();
		Logs.close_log();
	}

	public String toString() {
		String s = "";
		s+="Comparing: "+comparing.size()+" elements\n";
		s+=comparing.get_logs_elements()+"\n";
		s+="Compared: "+compared.size()+" elements\n";
		s+=compared.get_logs_elements()+"\n";
		return s;
	}
	
	/*
	 * 
	 */
	
	public void notSameSizeEnsembleException() {
		try {
			if(comparing.size() != compared.size()) {
				throw new NotSameSizeEnsembleException(comparing, compared);
			}
		}
		catch(NotSameSizeEnsembleException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	public void notSameSizeImportancesException() {
		try {
			if(comparing.size() != this.getEmotionalImpactPairs().size()) {
				throw new NotSameSizeImportancesException(this);
			}
		}
		catch(NotSameSizeImportancesException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	public boolean containsShiftedCause(int indice) {
		if(allCLs != null) {
			for(CauseConsequence cc : allCLs) {
				/*
				 * we check the key which is in the format "cause-consequence"
				 * so we check if the consequence is equal the indice we have
				 * and then we check if the cause is shifted, otherwise it's like there is no cause
				 */
				if(cc.getConsequence() == indice &&
						cc.getShiftCause() != 0) {
					return true;
				}
			}
		}
		return false;
	}

	public void clear() {
		comparing.clear();
		compared.clear();
		getEmotionalImpactPairs().clear();
		getMotionAmplitudePairs().clear();
		allCLs.clear();
		setEmotionalImpact(0.0);
		setMotionAmplitude(0.0);
		setTotalProbability(0.0);
	}
	
	/*
	 * 
	 */

	public Comparing getComparing() {
		return comparing;
	}
	
	public void setComparing(Comparing comparing) {
		this.comparing = comparing;
	}
	
	public Compared getCompared() {
		return compared;
	}
	
	public void setCompared(Compared compared) {
		this.compared = compared;
	}

	public Subconsciousness getSubconsciousness() {
		return subconsciousness;
	}

	public void setSubconsciousness(Subconsciousness subconsciousness) {
		this.subconsciousness = subconsciousness;
	}

	public ArrayList<CauseConsequence> getAllCLs() {
		return this.allCLs;
	}

	public void setAllCLs(ArrayList<CauseConsequence> allCLs) {
		this.allCLs = allCLs;
	}

	public double getTotalProbability() {
		return totalProbability;
	}

	public void setTotalProbability(double totalProbability) {
		this.totalProbability = totalProbability;
	}

	public double getEmotionalImpact() {
		return emotionalImpact;
	}

	public void setEmotionalImpact(double emotionalImpact) {
		this.emotionalImpact = emotionalImpact;
	}

	public double getMotionAmplitude() {
		return motionAmplitude;
	}

	public void setMotionAmplitude(double motionAmplitude) {
		this.motionAmplitude = motionAmplitude;
	}

	public ArrayList<Double> getEmotionalImpactPairs() {
		return emotionalImpactPairs;
	}

	public void setEmotionalImpactPairs(ArrayList<Double> emotionalImpactPairs) {
		this.emotionalImpactPairs = emotionalImpactPairs;
	}

	public ArrayList<Double> getMotionAmplitudePairs() {
		return motionAmplitudePairs;
	}

	public void setMotionAmplitudePairs(ArrayList<Double> motionAmplitudePairs) {
		this.motionAmplitudePairs = motionAmplitudePairs;
	}
	
}
