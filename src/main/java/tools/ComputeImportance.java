package tools;

import java.util.ArrayList;

import db.structure.Charge;
import db.structure.Element;
import exceptions.ChargesNullException;
import logs.Logs;
import magnetization.Magnetization;
import tools.PairType.Pair;

public abstract class ComputeImportance {
	
	public static double computeImportance(Element e1, Element e2, Pair pairType, boolean virtual, boolean absolute) {
		Logs.log("computing importance of the pair: type: "+pairType);
		//
		double importance = 0.0;
		//if we are on an equivalence
		if(pairType == Pair.EQUIVALENCE){
			importance += 
					calculateImportance(e1, virtual, absolute) 
					+ calculateImportance(e2, virtual, absolute);
		}
		//if we are on a deletion
		else if(pairType == Pair.DELETION) {
			importance -= calculateImportance(e2, virtual, absolute);
		}
		//else if we are on an addition
		else if(pairType == Pair.ADDITION) {
			importance += calculateImportance(e1, virtual, absolute);
		}
		//or if we're just on a classic difference
		else if(pairType == Pair.DIFFERENCE){
			importance += 
					calculateImportance(e1, virtual, absolute) 
					- calculateImportance(e2, virtual, absolute);
		}
		//
		Logs.close_log();
		//
		return importance;
	}
	
	public static double calculateImportance(Element e, boolean virtual, boolean absolute) {
		Logs.log("element: "+e.getContent()+", element_id: "+e.getId()+", e.charges: "+e.printCharges()+", virtual: "+virtual+", absolute: "+absolute);
		Logs.close_log();
		//
		if(e.getCharges() == null) return ((virtual) ? 1 : 2) * Magnetization.limitY;
		else if(absolute) return calculateAbsoluteImportance(e.getCharges());
		else return calculateImportance(e.getCharges(), virtual);
	}

	public static double calculateAbsoluteImportance(Element e) {
		return calculateAbsoluteImportance(e.getCharges());
	}
	
	public static double calculateAbsoluteImportance(ArrayList<Charge> charges) {
		double importance = 0.0;
		//
		for (Charge c : charges) {
			importance += calculateImportance(c.getId(), 1);
		}
		//
		return importance;
	}
	
	/*
	 * note that function calculating in relative value the importance
	 * are only used after prioritization
	 * as we need to test compounding, and Motion, only a this moment
	 */
	public static double calculateImportance(ArrayList<Charge> charges, boolean virtual) {
		if(charges == null) return ((virtual) ? 1 : 2) * Magnetization.limitY;
		else return calculateImportance(charges);
	}
	
	/*
	 * here we can't have charges to null, 
	 * if we call this function then that means it's for CL probability
	 * or that we know somehow that the element is not a new one
	 * and we don't want to bother with the virtual thing
	 */
	public static double calculateImportance(ArrayList<Charge> charges) {
		if(charges == null) chargesNullException();
		double importance = 0.0;
		//
		for (Charge c : charges) {
			importance += calculateImportance(c.getId(), c.getSign());
		}
		//
		return importance;
	}
	
	private static void chargesNullException() {
		try {
			throw new ChargesNullException();
		}
		catch(ChargesNullException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}

	public static double calculateImportance(int id, int sign) {
		return sign*Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((id - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
	}
	
}
