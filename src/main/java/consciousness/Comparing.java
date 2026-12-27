package consciousness;

import consciousness.tools.EnsembleComparison;
import db.structure.Ensemble;
import logs.Logs;

public class Comparing extends EnsembleComparison {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	//we set cursor to -1 when txt is empty so we don't have errors in Main when this is the case
	private int presentCursor = -1;
	
	public Comparing() {
		
	}

	public Comparing(String content) {
		super(content);
	}

	public Comparing(Ensemble ensemble) {
		super(ensemble);
	}

	//we add the unpredicted input in the comparing
	//note that here we didn't moved forward yet in the Main
	public void add_unprediction(String character) {
		Logs.log("Adding the unpredicted character");
		//
		String before = this.getContent().substring(0, getPresentCursor()+1);
		String after = this.getContent().substring(getPresentCursor()+1, this.getContent().length());
		this.setContent(before+character+after);
		/*
		 * move also the position of all the elements that begin at the position of the new unprediction now
		 * or after
		 */
		for(int i=0; i<this.size(); i++) {
			int position = this.get(i).getPosition();
			if(position >= getPresentCursor()+1) {
				this.get(i).setPosition(position+1);
			}
		}
		//
		Logs.close_log();
	}

	public void move_forward() {
		this.presentCursor++;
	}
	
	/*
	 * here we return only if there is an element right next to the present cursor
	 * and not overlapping or far away
	 */
	public int getIFirstElementRightAfterCursor() {
		for(int i=0; i<this.size(); i++) {
			int position = this.get(i).getPosition();
			if(position == getPresentCursor()+1) {
				return i;
			}
		}
		return -1;
	}

	public int getIFirstElementAfterCursorStrict() {
		for(int i=0; i<this.size(); i++) {
			int position = this.get(i).getPosition();
			if(position > getPresentCursor()) {
				return i;
			}
		}
		return -1;
	}
	
	public int getILastElementBeforeCursor() {
		int last = 0;
		for(int i=0; i<this.size(); i++) {
			int position = this.get(i).getPosition();
			if(position < getPresentCursor()+1) {
				last = i;
			}
		}
		return last;
	}
	
	public int getILastElementBeforeCursorStrict() {
		int last = 0;
		for(int i=0; i<this.size(); i++) {
			int position = this.get(i).getPosition();
			if(position+this.get(i).getContent().length() <= getPresentCursor()+1) {
				last = i;
			}
		}
		return last;
	}
	
	public String getPresentContent() {
		return this.content.substring(0, presentCursor+1);
	}
	
	public String getFutureContent() {
		return this.content.substring(presentCursor+1, content.length());
	}

	public int getPresentCursor() {
		return presentCursor;
	}

	public void setPresentCursor(int presentCursor) {
		this.presentCursor = presentCursor;
	}
	
}
