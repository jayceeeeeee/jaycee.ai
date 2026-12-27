package exceptions;

public class NotSameFamilyException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public NotSameFamilyException() {
		super("we should have same family on this pair of elements");
	}
	
}
