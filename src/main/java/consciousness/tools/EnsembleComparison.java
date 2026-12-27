package consciousness.tools;

import db.structure.Ensemble;

public abstract class EnsembleComparison extends Ensemble {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/*
	 * for the compared el and elel are for the new compared, not the initial one
	 * 
	 * note that for the comparing we don't set a pathInit like for the compared
	 * because the em would not be registered yet and therefore not fixed
	 * unlike the el part so we only set an el
	 * 
	 * here also note that we don't only need elel for the diffed el if there is but also for when we prioritize two times on a magnetization on present
	 */
	protected Ensemble el = null; //ensemble_left of the new compared
	/*
	 * ensemble_left of ensemble_left of the new compared 
	 * (in the compared we need this for when el is diffed to create a new path on it in Register)
	 * (in the comparing we need this bcz priotizations can create two el of id -1 before having register one)
	 */
	protected Ensemble elel = null;
	/*
	 * in the order from right to left (so after_comparing means between present and beginning_comparing)
	 */
	public enum ExtendedOn {
		AFTER_EM, 
		ON_EM, 
		BEFORE_EM,
		ON_EL
	}
	/*
	 * will only be useful for magnetization on present
	 */
	protected ExtendedOn extendedOn;
	
	/*
	 * 
	 */
	
	public EnsembleComparison() {
		
	}
	
	public EnsembleComparison(String content) {
		super(content);
	}

	public EnsembleComparison(Ensemble ensemble) {
		super(ensemble);
	}
	
	/*
	 * 
	 */
	
	public Ensemble getEl() {
		return el;
	}
	
	public void setEl(Ensemble el) {
		this.el = el;
	}
	
	public Ensemble getElel() {
		return elel;
	}
	
	public void setElel(Ensemble elel) {
		this.elel = elel;
	}

	public ExtendedOn getExtendedOn() {
		return extendedOn;
	}

	public void setExtendedOn(ExtendedOn extendedOn) {
		this.extendedOn = extendedOn;
	} 

	
	
}
