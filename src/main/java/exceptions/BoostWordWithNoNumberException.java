package exceptions;

public class BoostWordWithNoNumberException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public BoostWordWithNoNumberException() {
		super("the boost word has no number at the end");
	}
	
}
