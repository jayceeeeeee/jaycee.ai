package exceptions;

public class UpdateLinkConflictException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public UpdateLinkConflictException() {
		super("link already existing on this element, conflict");
	}

}
