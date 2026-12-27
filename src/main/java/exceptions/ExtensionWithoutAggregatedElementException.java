package exceptions;

public class ExtensionWithoutAggregatedElementException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public ExtensionWithoutAggregatedElementException() {
		super("we cannot have an extension in query if no agg_element is associated to it, this is impossible");
	}
	
}
