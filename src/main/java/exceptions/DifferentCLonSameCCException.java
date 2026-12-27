package exceptions;

public class DifferentCLonSameCCException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public DifferentCLonSameCCException() {
		super("we cannot have two different CLs on same cause-consequence, it's impossible");
	}

}
