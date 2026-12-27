package exceptions;

public class ExtensionTooLongException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public ExtensionTooLongException() {
		super("the extension cannot be that long - only max length of the comparing");
	}

}
