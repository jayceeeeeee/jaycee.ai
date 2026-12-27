package webapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import main.Main;

@SpringBootApplication
public class WebApp {
	
	/*
	 * 
	 */
	
	public static void main(String[] args) {
		Main.init();
		SpringApplication.run(WebApp.class, args);
	}
	
}
