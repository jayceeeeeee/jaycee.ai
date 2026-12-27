package exceptions;

public class NoDiffToMakeException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public NoDiffToMakeException() {
		super("we should have a diff to make here because it is supposed to be overlapping after magnetization on the path");
	}

}
