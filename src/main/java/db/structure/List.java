package db.structure;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonProperty;

import consciousness.Consciousness;
import exceptions.NoShiftException;
import exceptions.NotSameFamilyException;
import logs.Logs;

public class List {

	@JsonProperty("id")
	private int id;
	@JsonProperty("elements.id")
	private ArrayList<Integer> ids;
	@JsonProperty("elements.txt")
	private ArrayList<String> txts;
	
	public List() {
		
	}
	
	public List(int id, int id_element, String txt_element) {
		this.id = id;
		this.ids = new ArrayList<Integer>();
		ids.add(id_element);
		this.txts = new ArrayList<String>();
		txts.add(txt_element);
	}
	
	/*
	 * 
	 */

	public ShiftResult shift(int element_pointed, int shift) {
		Logs.log("element_pointed: "+element_pointed+", shift: "+shift+", list: "+id);
		//
		noShiftExcpetion(shift);
		for(int i=0; i<ids.size(); i++) {
			if(element_pointed == ids.get(i)) {
				if(i+shift >= ids.size() || i+shift < 0) return new ShiftResult("", element_pointed, shift);
				else return new ShiftResult(txts.get(i+shift), ids.get(i+shift), shift);
			}
		}
		//
		Logs.close_log();
		//
		return new ShiftResult("", element_pointed, shift);
	}

	public int calculateShift(Consciousness c, int indice) {
		if(c.getCompared().get(indice).getList_pointed() != id)  notSameFamilyException();
		//calculate shifts
		int shift = 0;
		int start_id = Math.min(c.getCompared().get(indice).getElement_pointed(), c.getComparing().get(indice).getElement_pointed());
		int end_id = Math.max(c.getCompared().get(indice).getElement_pointed(), c.getComparing().get(indice).getElement_pointed());
		if(start_id == end_id) return shift; // for avoiding useless query
		boolean began = false;
		boolean terminated = false;
		for(int i=0; i<ids.size(); i++) {
			if(ids.get(i) == start_id) {
				began = true;
			}
			if(ids.get(i) > start_id) {
				shift++;
			}
			if(ids.get(i) == end_id) {
				terminated = true;
				break;
			}
		}
		if(!began || !terminated) notSameFamilyException();
		//
		return ((c.getCompared().get(indice).getElement_pointed() < c.getComparing().get(indice).getElement_pointed()) ? 1 : -1) * shift;
	}
	
	/*
	 * 
	 */
	
	private void notSameFamilyException() {
		try {
			throw new NotSameFamilyException();
		}
		catch(NotSameFamilyException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private void noShiftExcpetion(int shift) {
		try {
			if(shift == 0) throw new NoShiftException();
		}
		catch (NoShiftException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public ArrayList<Integer> getIds() {
		return ids;
	}

	public void setIds(ArrayList<Integer> ids) {
		this.ids = ids;
	}

	public ArrayList<String> getTxts() {
		return txts;
	}

	public void setTxts(ArrayList<String> txts) {
		this.txts = txts;
	}
	
	/*
	 * 
	 */

	public class ShiftResult {
		
		public String txt;
		public int id;
		public int shift;
		
		public ShiftResult(String txt, int id, int shift) {
			this.txt = txt;
			this.id = id;
			this.shift = shift;
		}
		
	}
	
}
