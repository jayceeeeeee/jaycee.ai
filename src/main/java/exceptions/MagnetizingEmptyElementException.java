package exceptions;

public class MagnetizingEmptyElementException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MagnetizingEmptyElementException() {
		super("we can't magnetize empty elements");
	}
	
}
