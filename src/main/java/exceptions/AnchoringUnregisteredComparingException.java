package exceptions;

public class AnchoringUnregisteredComparingException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public AnchoringUnregisteredComparingException() {
		super("we cannot anchor a comparing whichis unregistered");
	}
	
}
