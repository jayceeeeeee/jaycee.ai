package exceptions;

public class NoMatchInPathException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public NoMatchInPathException() {
		super("there should be a match in this string after magnetization");
	}
	
}
