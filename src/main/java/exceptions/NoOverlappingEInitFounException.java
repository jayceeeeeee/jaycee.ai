package exceptions;

public class NoOverlappingEInitFounException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public NoOverlappingEInitFounException() {
		super("we should have at least one element overlapping at this part of the compared from eInit");
	}

}
