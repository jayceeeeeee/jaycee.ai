package exceptions;

public class NotRightListException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public NotRightListException() {
		super("the list of this CL family should be same as family of this element");
	}

}
