package db.cache;

import java.util.ArrayList;

import org.json.JSONArray;

import db.structure.CL;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import db.structure.Path.PathResult;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import register.tools.BulkRegister.UpdateChargeCL;
import register.tools.BulkRegister.UpdateChargeElement;
import register.tools.BulkRegister.UpdateElementList;

/*
 * IMPORTANT NOTE: the magnetization operation is not done here but in MagnetizationInJava
 * event if it follows the same principle of caching
 */

public interface OperationsFunctions {

	public int getMaxIdPath();
	
	public int getMaxIdEnsemble();
	
	public int getMaxIdElement();

	public int getMaxIdCharge();
	
	public int getMaxIdCL();
	
	public int getMaxIdList();
	
	public int getMaxEmId();
	
	public Path isNewEnsemble(int id_el, String txt_em, String aggregated_elements);
	
	public CL getCL(int list_cause, int list_consequence);
	
	public CL getCL(int list_cause, int list_consequence, String ratio);

	public JSONArray getCLs(int list_cause, int list_consequence);
	
	public Ensemble getEnsemble(int id);
	
	public Path getPathFromEmId(int id);
	
	public List getList(int id);

	public boolean isNewLink(int id_element);
	
	public void addChargesElement(ArrayList<UpdateChargeElement> chargesToRegister, ArrayList<Ensemble> ensemblesToRegister);
	
	public void addChargesCL(ArrayList<UpdateChargeCL> chargesToRegister);
	
	public void addElementsList(ArrayList<UpdateElementList> elementsToRegisterList);
	
	public void addLinkElements(ArrayList<Element> linksToUpdateElements, ArrayList<Ensemble> ensemblesToRegister);
	
	public JSONArray getPathsForVisualization(int size);

	public PathResult magnetize(Element element, Magnetization.Type type, boolean strict, BoostWords boost_words);
	
}
