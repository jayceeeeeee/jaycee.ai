package tools;

import db.structure.Element;

public abstract class Overlapping {

	public static boolean overlapping(Element e1, Element e2) {
		return overlappingBefore(e1, e2)
				|| overlappingAfter(e1, e2);
	}
	
	public static boolean overlappingStrict(Element e1, Element e2) {
		return overlappingBeforeStrict(e1, e2)
				|| overlappingAfterStrict(e1, e2);
	}
	
	/*
	 * includes when e1 completeley encompasses e2 (e2 inside e1)
	 */
	public static boolean overlappingBeforeStrict(Element e1, Element e2) {
		return (e1.getPosition() < e2.getPosition() && e1.getPosition()+e1.getContent().length() > e2.getPosition());
	}
	
	/*
	 * includes when e1 completeley encompasses e2 (e2 inside e1)
	 */
	public static boolean overlappingBeforeStrict(Element e1, int position) {
		return (e1.getPosition() < position && e1.getPosition()+e1.getContent().length() > position);
	}
	
	/*
	 * includes when e1 is inside e2
	 */
	public static boolean overlappingAfterStrict(Element e1, Element e2) {
		return (e1.getPosition() > e2.getPosition() && e2.getPosition()+e2.getContent().length() > e1.getPosition());
	}
	
	/*
	 * includes when e1 completeley encompasses e2 (e2 inside e1)
	 */
	public static boolean overlappingBefore(Element e1, Element e2) {
		return (e1.getPosition() <= e2.getPosition() && e1.getPosition()+e1.getContent().length() > e2.getPosition());
	}
	
	/*
	 * includes when e1 is inside e2
	 */
	public static boolean overlappingAfter(Element e1, Element e2) {
		return (e1.getPosition() >= e2.getPosition() && e2.getPosition()+e2.getContent().length() > e1.getPosition());
	}
	
	/*
	 * partially equal OR equal
	 * e1 cannot be greater than e2, otherwise it's not partially equal (we don't test both elements)
	 */
	public static boolean partiallyEqualFromLeft(Element e1, Element e2) {
		return e1.getContent().length() <= e2.getContent().length() 
				&& e2.getContent().substring(0, e1.getContent().length()).equals(e1.getContent());
	}

	public static boolean partiallyEqualInside(Element e1, Element e2) {
		return (e1.getPosition()-e2.getPosition())+e1.getContent().length() <= e2.getContent().length() 
				&& e1.getPosition() >= e2.getPosition() 
				&& e2.getContent().substring(e1.getPosition()-e2.getPosition(), (e1.getPosition()-e2.getPosition())+e1.getContent().length()).equals(e1.getContent());
	}
	
	public static boolean equal(Element e1, Element e2) {
		return (e1.getPosition() == e2.getPosition() && 
				e1.getContent().equals(e2.getContent()));
	}
	
}
