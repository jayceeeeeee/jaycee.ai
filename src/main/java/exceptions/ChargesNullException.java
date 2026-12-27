package exceptions;

public class ChargesNullException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public ChargesNullException() {
		super("charges shouldn't be null here");
	}

}
