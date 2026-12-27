package exceptions;

import db.structure.Ensemble;

public class NotSameSizeEnsembleException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public NotSameSizeEnsembleException(Ensemble e1, Ensemble e2) {
		super("NotSameSizeEnsembleException: e1: "+e1.size()+", e2: "+e2.size()
		+"\n"+e1.get_logs_elements()+"\n"+e2.get_logs_elements());
	}
	
}
