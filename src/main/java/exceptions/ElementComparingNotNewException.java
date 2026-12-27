package exceptions;

public class ElementComparingNotNewException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public ElementComparingNotNewException() {
		super("elements of the comparing should always be new");
	}

}
