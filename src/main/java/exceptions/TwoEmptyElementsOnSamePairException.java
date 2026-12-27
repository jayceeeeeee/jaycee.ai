package exceptions;

public class TwoEmptyElementsOnSamePairException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public TwoEmptyElementsOnSamePairException() {
		super("this pair of element conatins to empty elements which is impossible");
	}
	
}
