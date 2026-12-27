package exceptions;

public class EmptyEnsembleException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public EmptyEnsembleException() {
		super("ensemble shouldn't be empty here");
	}

}
