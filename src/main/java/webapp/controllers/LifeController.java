package webapp.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import magnetization.Magnetization;
import reflexion.Emotions;

@RestController
@RequestMapping("/api/life")
public class LifeController {
	
	@PostMapping("/threshold")
    public void setThreshold(@RequestBody double threshold) {
    	Emotions.emotionalThreshold = threshold;
    }

	@PostMapping("/decay")
    public void setDecay(@RequestBody double decay) {
    	Magnetization.decay = decay;
    }

	@PostMapping("/limity")
    public void setLimitY(@RequestBody double limitY) {
    	Magnetization.limitY = limitY;
    }

	@PostMapping("/limitx")
    public void setLimitX(@RequestBody int limitX) {
    	Magnetization.limitX = limitX;
    }
	
}
