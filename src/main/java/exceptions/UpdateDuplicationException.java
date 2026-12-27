package exceptions;

public class UpdateDuplicationException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public UpdateDuplicationException() {
		super("the charge has already been added/updated to this ensemble");
	}
	
}
