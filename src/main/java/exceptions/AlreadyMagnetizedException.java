package exceptions;

public class AlreadyMagnetizedException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public AlreadyMagnetizedException() {
		super("this element is already magnetized");
	}
}
