package exceptions;

public class UpdateListException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public UpdateListException() {
		super("element already added to the list, update conflict");
	}

}
