package db.structure;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Charge {

	@JsonProperty("id")
	private int id;
	@JsonProperty("sign")
	private int sign;
	
	public Charge() {
		
	}
	
	public Charge(int id, int sign) {
		this.id = id;
		this.sign = sign;
	}
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getSign() {
		return sign;
	}
	public void setSign(int sign) {
		this.sign = sign;
	}
	
}
