package webapp.tools;

public class OutputData {
	
	public enum InputState {
		WAITING,
		RUNNING,
		VALIDATING
	}
	
	private InputState state;
	private String validatedInput;
	private String presentContent;
	private String futureContent;
	
	/*
	 * 
	 */
	
	public OutputData() {
		
	}
	
	public OutputData(InputState state, String validatedIntput, String presentContent, String futureContent) {
		this.state = state;
		this.validatedInput = validatedIntput;
		this.presentContent = presentContent;
		this.futureContent = futureContent;
	}
	
	/*
	 * 
	 */

	public String getValidatedInput() {
		return validatedInput;
	}

	public void setValidatedInput(String validatedInput) {
		this.validatedInput = validatedInput;
	}

	public InputState getState() {
		return state;
	}

	public void setState(InputState state) {
		this.state = state;
	}

	public String getPresentContent() {
		return presentContent;
	}

	public void setPresentContent(String presentContent) {
		this.presentContent = presentContent;
	}

	public String getFutureContent() {
		return futureContent;
	}

	public void setFutureContent(String futureContent) {
		this.futureContent = futureContent;
	}

}
