package exceptions;

public class PutCLWithoutFamilyPointedException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public PutCLWithoutFamilyPointedException() {
		super("trying to put a cl in allcls without families pointed.");
	}

}
