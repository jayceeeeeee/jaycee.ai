package exceptions;

import consciousness.Consciousness;

public class NotSameSizeImportancesException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public NotSameSizeImportancesException(Consciousness c) {
		super("Not same size importances, ca_size: "+c.getComparing().size()+", importancessize: "+c.getEmotionalImpactPairs().size());
	}
	
}
