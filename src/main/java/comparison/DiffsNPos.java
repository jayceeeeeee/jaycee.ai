package comparison;
import java.util.LinkedList;

public class DiffsNPos {

	private LinkedList<DiffMatchPatch.Diff> diffs;
	private LinkedList<String> strings_comparing;
	private LinkedList<String> strings_compared;
	private LinkedList<Integer> positions_comparing;
	private LinkedList<Integer> positions_compared;
	
	public DiffsNPos(LinkedList<DiffMatchPatch.Diff> diffs) {
		this.diffs = diffs;
		strings_comparing = new LinkedList<String>();
		strings_compared = new LinkedList<String>();
		positions_comparing = new LinkedList<Integer>();
		positions_compared = new LinkedList<Integer>();
	}
	
	/*
	 * 
	 */
	
	public void merge_compared_diff_on_left(int i) {
		strings_compared.set(i-1, strings_compared.get(i-1)+strings_compared.get(i));
		positions_compared.set(i-1, positions_compared.get(i-1));
	}
	
	public void merge_compared_diff_on_right(int i) {
		strings_compared.set(i+1, strings_compared.get(i)+strings_compared.get(i+1));
		positions_compared.set(i+1, positions_compared.get(i));
	}
	
	/*
	 * note that diffs.size is not necessarily same size as those lists that's why we don't touch it
	 */
	public void delete_pair(int i) {
		strings_comparing.remove(i);
		strings_compared.remove(i);
		positions_comparing.remove(i);
		positions_compared.remove(i);
	}
	
	public void add_pair(int i, String string_comparing, String string_compared, int position_comparing, int position_compared) {
		strings_comparing.add(i, string_comparing);
		strings_compared.add(i, string_compared);
		positions_comparing.add(i, position_comparing);
		positions_compared.add(i, position_compared);
	}
	
	/*
	 * 
	 */
	
	public void add_diff(DiffMatchPatch.Operation operation, String txt, int position) {
		if(!merge_same_diff(operation, txt, position)) {
			diffs.add(position, new DiffMatchPatch.Diff(operation, txt));
		}
	}
	
	private boolean merge_same_diff(DiffMatchPatch.Operation operation, String txt, int position) {
		//we merge if there is same diff type next to it
		if(diffs.size() > position && 
				diffs.get(position).operation == operation) {
			diffs.get(position).text = txt+diffs.get(position).text;
			return true;
		}
		//same here but other way
		else if(position-1 >= 0 && 
				diffs.get(position-1).operation == operation) {
			diffs.get(position-1).text = diffs.get(position-1).text+txt;
			return true;
		}
		else if(operation == DiffMatchPatch.Operation.INSERT && 
				diffs.size() > position+1 &&
				diffs.get(position).operation == DiffMatchPatch.Operation.DELETE &&
				diffs.get(position+1).operation == DiffMatchPatch.Operation.INSERT) {
			diffs.get(position+1).text = txt+diffs.get(position+1).text;
			return true;
		}
		else if(operation == DiffMatchPatch.Operation.DELETE && 
				position-2 >= 0 &&
				diffs.get(position-1).operation == DiffMatchPatch.Operation.INSERT &&
				diffs.get(position-2).operation == DiffMatchPatch.Operation.DELETE) {
			diffs.get(position-2).text = diffs.get(position-2).text+txt;
			return true;
		}
		return false;
	}
	
	/*
	 * 
	 */
	
	//we add the positions of each diff to the diffs of google match patch which does not do it by itself
	public void find_pos() {
		//incremental position variables
		int position_comparing = 0;
		int position_compared = 0;
		//
		strings_comparing.clear();
		strings_compared.clear();
		positions_comparing.clear();
		positions_compared.clear();
		//we loop on the diffs
		for (int i=0; i<diffs.size(); i++) {
			DiffMatchPatch.Diff diff = diffs.get(i);
			DiffMatchPatch.Diff next_diff = (i < diffs.size()-1) ? diffs.get(i+1) : null;
			DiffMatchPatch.Diff previous_diff = (i > 0) ? diffs.get(i-1) : null;
			//if this is equal we just move forward
            if(diff.operation.equals(DiffMatchPatch.Operation.EQUAL)) {
            	strings_comparing.add(diff.text);
            	strings_compared.add(diff.text);
            	positions_comparing.add(position_comparing);
            	positions_compared.add(position_compared);
            	position_comparing += diff.text.length();
            	position_compared += diff.text.length();
            }
            //otherwise if c a delete then we check if there is an insert after which case it is a pair of differences, otherwise there is an empty element in the compared
            else if(diff.operation.equals(DiffMatchPatch.Operation.DELETE)) {
            	strings_comparing.add(diff.text);
            	//empty element
            	if(next_diff == null || !next_diff.operation.equals(DiffMatchPatch.Operation.INSERT)) {
            		strings_compared.add("");
                	positions_compared.add(position_compared);
            	}
            	positions_comparing.add(position_comparing);
            	position_comparing += diff.text.length();
            }
            //if not if c an insert then we check if there is a delete before in which case it is a pair of differences, if not it is that there is an empty element in the comparing
            else if(diff.operation.equals(DiffMatchPatch.Operation.INSERT)) {
            	strings_compared.add(diff.text);
            	//empty element
            	if(previous_diff == null || !previous_diff.operation.equals(DiffMatchPatch.Operation.DELETE)) {
                	strings_comparing.add("");
                	positions_comparing.add(position_comparing);
            	}
            	positions_compared.add(position_compared);
            	position_compared += diff.text.length();
            }
        }
		//exceptions
		if(strings_compared.size() == 0) {
			strings_compared.add("");
			positions_compared.add(position_compared);
		}
		if(strings_comparing.size() == 0) {
			strings_comparing.add("");
			positions_comparing.add(position_comparing);
		}
	}
	
	/*
	 * 
	 */
	
	public LinkedList<DiffMatchPatch.Diff> getDiffs(){
		return diffs;
	}

	public LinkedList<String> getStrings_comparing() {
		return strings_comparing;
	}

	public LinkedList<String> getStrings_compared() {
		return strings_compared;
	}

	public LinkedList<Integer> getPositions_comparing() {
		return positions_comparing;
	}

	public LinkedList<Integer> getPositions_compared() {
		return positions_compared;
	}
	
}
