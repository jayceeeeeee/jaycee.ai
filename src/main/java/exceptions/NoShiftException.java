package exceptions;

public class NoShiftException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public NoShiftException() {
		super("no shift is impossible here");
	}
	
}
