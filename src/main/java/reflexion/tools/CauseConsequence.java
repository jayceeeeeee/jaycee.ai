package reflexion.tools;

import consciousness.Consciousness;
import db.structure.CL;
import db.structure.List;
import exceptions.PutCLWithoutFamilyPointedException;
import main.Main;
import tools.ComputeImportance;

public class CauseConsequence {
	
	private String key;
	private int cause;
	private int consequence;
	//
	private List listCause = null;
	private List listConsequence = null;
	private int list_pointed_cause = -1;
	private int list_pointed_consequence = -1;
	private int shiftCause = 0; //shift we had on the cause
	private int shiftConsequence = 0; //shift we applied on the consequence
	private CL cl;
	private double motionAmplitudeConsequence = 0.0; //the motion amplitude (like emotional impact but not in Absolute Value this time) it had on the consciousness once applied, we need this because of the combinations of cls that can happen on a same pair of elements
	private double probability = 0.0; //the probability it has on the cl

	public CauseConsequence() {
		
	}
	
	/*
	 * used for implicitreflexion, where no conciousness is implied
	 * and by consciousreflexion when freezeing and setting cl to null to pass it to applycl
	 */
	public CauseConsequence(int cause, int consequence, CL cl) {
		this.cl = cl;
		/*
		 * cl can be null when we use cc for removing a cl in applycl in conscious reflexion when we freeze
		 * 
		 * and cl.charges can be null when we jsut created it in defaultreflexion
		 */
		if(cl != null && cl.getCharges() != null) this.probability = ComputeImportance.calculateImportance(cl.getCharges());
		this.cause = cause;
		this.consequence = consequence;
		this.key = cause+","+consequence;
	}
	
	public CauseConsequence(Consciousness consciousness, int cause, int consequence, CL cl) {
		this(cause, consequence, cl);
		//
		this.list_pointed_cause = consciousness.getComparing().get(cause).getList_pointed(); 
		this.list_pointed_consequence = consciousness.getComparing().get(consequence).getList_pointed();
		putCLWithoutFamilyPointedException(list_pointed_cause, list_pointed_consequence);
		this.listCause = Main.operations.getList(list_pointed_cause);
		this.listConsequence = Main.operations.getList(list_pointed_consequence);
		this.shiftCause = listCause.calculateShift(consciousness, cause);
		this.shiftConsequence = listConsequence.calculateShift(consciousness, consequence);
	}
	
	/*
	 * 
	 */
	
	public void updateShifts(Consciousness consciousness) {
		this.shiftCause = listCause.calculateShift(consciousness, cause);
		this.shiftConsequence = listConsequence.calculateShift(consciousness, consequence);
	}
	
	/*
	 * 
	 */
	
	public boolean equals(Object o) {
		if(o == this) return true;
		else if (!(o instanceof CauseConsequence)) {
            return false;
        }
		else {
			CauseConsequence cc = (CauseConsequence)o;
			return cc.getKey().equals(this.getKey());
		}
	}
	
	public String toString() {
		return "key: "+key+", {"+cl.toString()+"}";
	}
	
	/*
	 * 
	 */
	
	public void putCLWithoutFamilyPointedException(int list_pointed_cause, int list_pointed_consequence) {
		if(list_pointed_cause == -1 || list_pointed_consequence == -1) {
			try {
				throw new PutCLWithoutFamilyPointedException();
			}
			catch(PutCLWithoutFamilyPointedException e) {
				e.printStackTrace();
				System.exit(0);
			}
		}
	}
	
	/*
	 * 
	 */
	
	public List getListCause() {
		return listCause;
	}

	public void setListCause(List listCause) {
		this.listCause = listCause;
	}

	public List getListConsequence() {
		return listConsequence;
	}

	public void setListConsequence(List listConsequence) {
		this.listConsequence = listConsequence;
	}

	public int getList_pointed_cause() {
		return list_pointed_cause;
	}

	public void setList_pointed_cause(int list_pointed_cause) {
		this.list_pointed_cause = list_pointed_cause;
	}

	public int getList_pointed_consequence() {
		return list_pointed_consequence;
	}

	public void setList_pointed_consequence(int list_pointed_consequence) {
		this.list_pointed_consequence = list_pointed_consequence;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public int getCause() {
		return cause;
	}

	public void setCause(int cause) {
		this.cause = cause;
	}

	public int getConsequence() {
		return consequence;
	}

	public void setConsequence(int consequence) {
		this.consequence = consequence;
	}

	public CL getCl() {
		return cl;
	}

	public void setCl(CL cl) {
		this.cl = cl;
	}

	public int getShiftConsequence() {
		return shiftConsequence;
	}

	public void setShiftConsequence(int shiftConsequence) {
		this.shiftConsequence = shiftConsequence;
	}

	public int getShiftCause() {
		return shiftCause;
	}

	public void setShiftCause(int shiftCause) {
		this.shiftCause = shiftCause;
	}

	public double getProbability() {
		return probability;
	}

	public void setProbability(double probability) {
		this.probability = probability;
	}

	public double getMotionAmplitudeConsequence() {
		return motionAmplitudeConsequence;
	}

	public void setMotionAmplitudeConsequence(double motionAmplitudeConsequence) {
		this.motionAmplitudeConsequence = motionAmplitudeConsequence;
	}
	
}
