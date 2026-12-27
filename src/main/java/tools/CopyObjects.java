package tools;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.commons.beanutils.BeanUtils;

import consciousness.Compared;
import consciousness.Comparing;
import consciousness.Consciousness;
import db.structure.CL;
import db.structure.Charge;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import db.structure.Path.ElementPath;
import reflexion.tools.CauseConsequence;

public abstract class CopyObjects {

	public static <T> ArrayList<T> copyArrayListGeneral(ArrayList<T> srcList) {
	    ArrayList<T> destList = new ArrayList<T>();
        for (T srcObj : srcList) {
            destList.add(copyObject(srcObj));
        }
	    return destList;
	}

	public static Ensemble copyArrayListEnsemble(Ensemble srcList) {
		if(srcList == null) return null;
	    Ensemble destList = copyObjectEnsemble(srcList);
	    destList.clear();
        for (Element srcObj : srcList) {
            destList.add(copyObjectElement(srcObj));
        }
	    return destList;
	}

	public static Comparing copyArrayListComparing(Comparing srcList) {
		Comparing destList = copyObject(srcList);
		destList.clear();
		destList.setEl((srcList.getEl() != null) ? copyArrayListEnsemble(srcList.getEl()) : null);
		destList.setElel((srcList.getElel() != null) ? copyArrayListEnsemble(srcList.getElel()) : null);
		destList.setExtendedOn(srcList.getExtendedOn());
        for (Element srcObj : srcList) {
            destList.add(copyObject(srcObj));
        }
	    return destList;
	}

	public static Compared copyArrayListCompared(Compared srcList) {
		Compared destList = copyObject(srcList);
		destList.clear();
		destList.setPathInit(copyObjectPath(srcList.getPathInit()));
		destList.setEl(srcList.getEl() == null ? null : copyArrayListEnsemble(srcList.getEl()));
		destList.setElel(srcList.getElel() == null ? null : copyArrayListEnsemble(srcList.getElel()));
		destList.setExtendedOn(srcList.getExtendedOn());
        for (Element srcObj : srcList) {
            destList.add(copyObject(srcObj));
        }
	    return destList;
	}
	
	/*
	 * 
	 */
	
	public static <T> T copyObject(T srcObj) {
		try {
            @SuppressWarnings("unchecked")
            T destObj = (T) srcObj.getClass().getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(destObj, srcObj);
            return destObj;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | IllegalArgumentException | NoSuchMethodException | SecurityException ex) {
	        throw new RuntimeException(ex);
	    }
	}
	
	public static <T> T copyObjectEnsemble(T srcObj) {
		try {
            @SuppressWarnings("unchecked")
            T destObj = (T) Ensemble.class.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(destObj, srcObj);
            return destObj;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | IllegalArgumentException | NoSuchMethodException | SecurityException ex) {
	        throw new RuntimeException(ex);
	    }
	}
	
	public static Element copyObjectElement(Element srcObj) {
		try {
            Element destObj = Element.class.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(destObj, srcObj);
            if(srcObj.getCharges() == null) destObj.setCharges(null);
            else {
	            destObj.setCharges(new ArrayList<Charge>());
	            for(int i=0; i<srcObj.getCharges().size(); i++) {
	            	destObj.getCharges().add(copyObject(srcObj.getCharges().get(i)));
	            }
            }
            return destObj;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | IllegalArgumentException | NoSuchMethodException | SecurityException ex) {
	        throw new RuntimeException(ex);
	    }
	}
	
	public static Path copyObjectPath(Path srcObj) {
		if(srcObj == null) return null;
		try {
            Path destObj = Path.class.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(destObj, srcObj);
            destObj.setEl(CopyObjects.copyArrayListEnsemble(srcObj.getEl()));
            destObj.setEm(CopyObjects.copyArrayListEnsemble(srcObj.getEm()));
            //
            if(srcObj.getElAggregatedElmts() != null) {
	            destObj.setElAggregatedElmts(new HashMap<String, java.util.List<Integer>>());
	            for(String key : srcObj.getElAggregatedElmts().keySet()) {
	            	ArrayList<Integer> aggElementTmp = new ArrayList<Integer>();
	            	for(int i=0; i<srcObj.getElAggregatedElmts().get(key).size(); i++) {
	            		aggElementTmp.add(srcObj.getElAggregatedElmts().get(key).get(i));
	            	}
	            	destObj.getElAggregatedElmts().put(new String(key), aggElementTmp);
	            }
            }
            //
            destObj.setEmAggregatedElmts(new HashMap<String, java.util.List<Integer>>());
            for(String key : srcObj.getEmAggregatedElmts().keySet()) {
            	ArrayList<Integer> aggEmementTmp = new ArrayList<Integer>();
            	for(int i=0; i<srcObj.getEmAggregatedElmts().get(key).size(); i++) {
            		aggEmementTmp.add(srcObj.getEmAggregatedElmts().get(key).get(i));
            	}
            	destObj.getEmAggregatedElmts().put(new String(key), aggEmementTmp);
            }
            //
            if(srcObj.getElElements() != null) {
	            destObj.setElElements(new ArrayList<ElementPath>());
	            for(ElementPath ep : srcObj.getElElements()) {
	            	destObj.getElElements().add(new ElementPath(ep.getId(), ep.getContent(), ep.getPosition(), ep.getKeyAggregated()));
	            }
            }
            //
            destObj.setEmElements(new ArrayList<ElementPath>());
            for(ElementPath ep : srcObj.getEmElements()) {
            	destObj.getEmElements().add(new ElementPath(ep.getId(), ep.getContent(), ep.getPosition(), ep.getKeyAggregated()));
            }
            //
            destObj.setCharges(new ArrayList<Integer>());
            for(int i=0; i<srcObj.getCharges().size(); i++) {
            	destObj.getCharges().add(srcObj.getCharges().get(i));
            }
            //
            return destObj;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | IllegalArgumentException | NoSuchMethodException | SecurityException ex) {
	        throw new RuntimeException(ex);
	    }
	}
	
	public static CL copyObjectCl(CL srcObj) {
		if(srcObj == null) return null;
		try {
            CL destObj = CL.class.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(destObj, srcObj);
            if(srcObj.getCharges() == null) destObj.setCharges(null);
            else {
	            destObj.setCharges(new ArrayList<Charge>());
	            for(int i=0; i<srcObj.getCharges().size(); i++) {
	            	destObj.getCharges().add(copyObject(srcObj.getCharges().get(i)));
	            }
            }
            return destObj;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | IllegalArgumentException | NoSuchMethodException | SecurityException ex) {
	        throw new RuntimeException(ex);
	    }
	}

	public static Consciousness copyObjectConsciousness(Consciousness consciousness) {
		Consciousness copy = copyObject(consciousness);
		copy.setCompared(copyArrayListCompared(copy.getCompared()));
		copy.setComparing(copyArrayListComparing(copy.getComparing()));
		copy.setAllCLs(copyObjectAllCLs(consciousness.getAllCLs()));
		return copy;
	}
	
	public static ArrayList<CauseConsequence> copyObjectAllCLs(ArrayList<CauseConsequence> allCLs) {
		ArrayList<CauseConsequence> allCLsCopy = new ArrayList<CauseConsequence>();
		for(CauseConsequence cc : allCLs) {
			CauseConsequence cc_new = copyObject(cc);
			if(cc.getListCause() != null) cc_new.setListCause(copyObjectList(cc.getListCause()));
			if(cc.getListConsequence() != null) cc_new.setListConsequence(copyObjectList(cc.getListConsequence()));
			if(cc.getCl() != null) cc_new.setCl(copyObjectCl(cc.getCl()));
			allCLsCopy.add(cc_new);
		}
		return allCLsCopy;
	}
	
	public static List copyObjectList(List srcObj) {
		if(srcObj == null) return null;
		List destObj = copyObject(srcObj);
		//
		destObj.setIds(new ArrayList<Integer>(srcObj.getIds()));
		destObj.setTxts(new ArrayList<String>(srcObj.getTxts()));
		//
		return destObj;
	}
	
}
