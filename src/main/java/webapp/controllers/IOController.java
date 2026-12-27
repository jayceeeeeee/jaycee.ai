package webapp.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import logs.Logs;
import main.Main;
import webapp.tools.OutputData;
import webapp.tools.OutputData.InputState;

@RestController
@RequestMapping("/api/io")
public class IOController {
	
	private boolean validating = false;
	private String input_before_validating = "";
	private String present_content_before_validating = "";

    @GetMapping("/output")
    public OutputData getPresent() {
		//the state
		InputState state = getState();
		//the already processed input
		String validatedInput = input_before_validating + 
				Main.input.substring(0, Math.min(Main.input.length(), Main.i_char_input+1));
		//before futur
		String presentContent = present_content_before_validating + 
				((Main.consciousness != null) ? Main.consciousness.getComparing().getPresentContent() : "");
		//the output (prediction/futur)
		String futureContent = (Main.consciousness != null) ? Main.consciousness.getComparing().getFutureContent() : "";
		//
		return new OutputData(state, validatedInput, presentContent, futureContent);
    }

    @PostMapping("/input")
    public String inputData(@RequestBody String input) {
    	InputState state = getState();
    	if(state == InputState.WAITING) {
    		input_before_validating = "";
    		present_content_before_validating = "";
	    	Main.input = input;
	    	Main.processInput();
	    	return "{\"success\": 1}";
    	}
    	return "{\"success\": 0}";
    }

    @PostMapping("/validate")
    public void inputData() {
    	if(Main.consciousness != null) {
        	InputState state = getState();
        	if(state == InputState.WAITING) {
		    	validating = true;
		    	input_before_validating = Main.input;
		    	present_content_before_validating = ((Main.consciousness != null) ? Main.consciousness.getComparing().getPresentContent() : "");
		    	Main.input = Main.consciousness.getComparing().getFutureContent();
		    	Main.processInput();
        	}
    	}
    }

    @PostMapping("/clear")
    public void clearData() {
    	InputState state = getState();
    	if(state == InputState.WAITING) {
    		input_before_validating = "";
    		present_content_before_validating = "";
    		Main.deleteAndcreateIndexes();
    		Main.input = "";
    		Main.i_char_input = -1;
    		Main.consciousness = null;
    		Logs.close();
    		Logs.open();
    		validating = false;
    	}
    }
    
    /*
     * 
     */
	
	private InputState getState() {
		InputState state = InputState.WAITING;
		if(Main.i_char_input == -1 || Main.i_char_input == Main.input.length()) {
			state = InputState.WAITING;
			validating = false;
		}
		else if(validating) {
			state = InputState.VALIDATING;
		}
		else {
			state = InputState.RUNNING;
		}
		return state;
	}
}
