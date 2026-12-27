package tools;

import consciousness.Consciousness;
import db.structure.Element;
import logs.Logs;

public abstract class PairType {

	public static enum Pair {
	  EQUIVALENCE,
	  DELETION,
	  ADDITION, 
	  DIFFERENCE
	}
	
	/*
	 * we don't need to check if same id, as ids will only change during reflexion
	 * and we never check the pairtype during that part of the algorithm, only before it begins
	 */
	public static Pair determinePair(Consciousness c, int i) {
		return determinePair(c.getComparing().get(i), c.getCompared().get(i));
	}
	
	public static Pair determinePair(Element element_comparing, Element element_compared) {
		return determinePair(element_comparing.getContent(), element_compared.getContent());
	}
	
	public static Pair determinePair(String element_comparing, String element_compared) {
		//if we are on an equivalence
		if(element_comparing.equals(element_compared)){
			return Pair.EQUIVALENCE;
		}
		else {
			//if we are on a deletion
			if(element_comparing.equals("")) {
				return Pair.DELETION;
			}
			//else if we are on an addition
			else if(element_compared.equals("")) {
				return Pair.ADDITION;
			}
			//or if we're just on a classic difference
			else {
				return Pair.DIFFERENCE;
			}
		}
	}
	
	/*
	 * like isshiftedpair but
	 * includes equivalances as well
	 * even those of the past, even if the latter cannot be shifted, it is supposedly shiftable on a future magnetization
	 * and we need it to apply cl confirmations, so we keep registering them even with a shift of 0 for later use
	 * 
	 * that also means (bcz we test if same family)
	 * thtat we don't do confirmations of cl on equivalences that didn't inherit family pointed from compared
	 * and anw if it didn't then it shouldn't be same family so it shouldn't even correspond to any existing CL, paradox
	 */
	public static boolean isShiftablePair(Consciousness c, int i) {
		Logs.log("we look if pair "+i+" is shiftable, ca_element: "+
				c.getComparing().get(i).getContent()+", ce_element: "+
				c.getCompared().get(i).getContent()+
				", list_pointed_ca: "+c.getComparing().get(i).getList_pointed()+
				", list_pointed_ce: "+c.getCompared().get(i).getList_pointed());
		Logs.close_log();
		//
		Pair pairType = determinePair(c, i);
		return (//check if we're on a difference first or equivalence in future
					(
						pairType == Pair.DIFFERENCE || 
						pairType == Pair.EQUIVALENCE
					) && 
					//and on same family, since only relative shifting are allowed (same list)
					isSameListPointedPair(c, i)
				);
	}
	
	public static boolean isShiftedPair(Consciousness c, int i) {
		Pair pairType = determinePair(c, i);
		return (//check if we're on a difference first
					(
						pairType == Pair.DIFFERENCE || 
						pairType == Pair.EQUIVALENCE
					) && 
					//and on same family, since only relative shifting are allowed (same list)
					isSameListPointedPair(c, i) && 
					//this condition is useful for when a shift brings back on an equivlence (so we test the ids and not the text)
					c.getComparing().get(i).getElement_pointed() != c.getCompared().get(i).getElement_pointed()
				);
	}
	
	private static boolean isSameListPointedPair(Consciousness c, int i) {
		return (c.getComparing().get(i).getList_pointed() != -1 && 
				c.getComparing().get(i).getList_pointed() == c.getCompared().get(i).getList_pointed());
	}
	
}
