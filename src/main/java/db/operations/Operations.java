package db.operations;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.http.ParseException;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import db.cache.OperationsFunctions;
import db.cache.OperationsInJava;
import db.structure.CL;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import db.structure.Path.PathResult;
import logs.Logs;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import main.Main;
import register.tools.BulkRegister.UpdateChargeCL;
import register.tools.BulkRegister.UpdateChargeElement;
import register.tools.BulkRegister.UpdateElementList;
import tools.ReadFile;

public class Operations implements OperationsFunctions {
	
	/*
	 * all our queries and scripts
	 */
	private String query_get_max_id = ReadFile.fromFileToString("./queries/get_max_id.json");
	private String query_get_id = ReadFile.fromFileToString("./queries/get_id.json");
	private String query_get_em_id = ReadFile.fromFileToString("./queries/get_em_id.json");
	private String query_is_new_ensemble = ReadFile.fromFileToString("./queries/is_new_ensemble.json");
	private String query_add_charge_ensemble = ReadFile.fromFileToString("./queries/add_charge_ensemble.json");
	private String query_add_charge_path = ReadFile.fromFileToString("./queries/add_charge_path.json");
	private String query_add_charge_cl = ReadFile.fromFileToString("./queries/add_charge_cl.json");
	private String query_add_element_list = ReadFile.fromFileToString("./queries/add_element_list.json");
	private String query_get_el_range_visualization = ReadFile.fromFileToString("./queries/get_el_range_visualization.json");
	private String query_get_cls = ReadFile.fromFileToString("./queries/get_cls.json");
	private String query_get_cls_ratio = ReadFile.fromFileToString("./queries/get_cls_ratio.json");
	private String query_is_new_link = ReadFile.fromFileToString("./queries/is_new_link.json");
	private String query_add_links_elements = ReadFile.fromFileToString("./queries/add_links_elements.json");
	private String script_add_charge_ensemble = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/add_charge_ensemble.java");
	private String script_add_charge_path = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/add_charge_path.java");
	private String script_add_charge_cl = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/add_charge_cl.java");
	private String script_add_element_list = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/add_element_list.java");
	private String script_is_new_ensemble = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/is_new_ensemble.java");
	private String script_get_cls = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/get_cls.java");
	private String script_is_new_link = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/is_new_link.java");
	private String script_add_links_elements = ReadFile.fromScriptToString("./src/main/java/tools/scriptspainless/add_links_elements.java");
	
	/*
	 * for cache management and querying
	 */
	private OperationsInJava operationsInJava = new OperationsInJava();
	
	public Operations() {
		
	}
	
	public int getMaxIdPath() {
		int maxInJava = operationsInJava.getMaxIdPath();
		return Math.max(maxInJava, getMax(Main.indexPath, "id"));
	}
	
	public int getMaxIdEnsemble() {
		int maxInJava = operationsInJava.getMaxIdEnsemble();
		return Math.max(maxInJava, getMax(Main.indexEnsemble, "id"));
	}
	
	public int getMaxIdElement() {
		int maxInJava = operationsInJava.getMaxIdElement();
		return Math.max(maxInJava, getMax(Main.indexEnsemble, "elements.id"));
	}

	public int getMaxIdCharge() {
		int maxInJava = operationsInJava.getMaxIdCharge();
		return Math.max(maxInJava, Math.max(getMax(Main.indexEnsemble, "elements.charges.id"), getMax(Main.indexCL, "charges.id")));
	}
	
	public int getMaxIdCL() {
		int maxInJava = operationsInJava.getMaxIdCL();
		return Math.max(maxInJava, getMax(Main.indexCL, "id"));
	}
	
	public int getMaxIdList() {
		int maxInJava = operationsInJava.getMaxIdList();
		return Math.max(maxInJava, getMax(Main.indexList, "id"));
	}
	
	public int getMaxEmId() {
		int maxInJava = operationsInJava.getMaxEmId();
		return Math.max(maxInJava, getMax(Main.indexPath, "ensemble_middle.id"));
	}
	
	private int getMax(String index, String field) {
		String processed_query = query_get_max_id.replaceAll("\\{\\{field\\}\\}", ""+field);
		//
		JSONObject jo = getJSONFromResponse(Main.client.searchQuery(index, processed_query, 0));
		int maxId = 0;
		//we extract the value
		Object value = jo.getJSONObject("aggregations").getJSONObject("max_id").get("value");
		//we test if it exists and then convert it to an int
		if(value.getClass().equals(BigDecimal.class)) {
			maxId = 
				((BigDecimal)
					(
						value
					)
				).intValue();
		}
		//
		return maxId;
	}
	
	public Path isNewEnsemble(int id_el, String txt_em, String aggregated_elements) {
		Path resultInJava = operationsInJava.isNewEnsemble(id_el, txt_em, aggregated_elements);
		if(resultInJava != null) return resultInJava;
		else {
			String processed_query = query_is_new_ensemble.replaceAll("\\{\\{id_el\\}\\}", ""+id_el)
					.replaceAll("\\{\\{script\\}\\}", script_is_new_ensemble)
					.replaceAll("\\{\\{txt_em\\}\\}", txt_em)
					.replaceAll("\\{\\{aggregated_elements\\}\\}", aggregated_elements);
			//
			return JSONManipulation.fromJSONToPath(
				getJSONFromResponse(
				Main.client.searchQuery(Main.indexPath, processed_query, 1)));
		}
	}
	
	/*
	 * for now we get all the results
	 * but maybe we should put a limit/filter at some point
	 * 
	 * also note that the script in this query takes signs of the charges into account
	 * because we rank cls through their sign first and value after, this is their probability defined by the emotional mechanism of elements
	 * 
	 * but the painless script use a sigmoid function to rank them as no negative scores are allowed
	 * so it keeps the order but doesn't return the exact score based on charges, 
	 * which is not important as we just want to sort them
	 * but in java we'll use the charges of course
	 */
	public CL getCL(int list_cause, int list_consequence) {
		CL resultInJava = operationsInJava.getCL(list_cause, list_consequence);
		if(resultInJava != null) return resultInJava;
		else return getCL(list_cause, list_consequence, "");
	}
	
	public CL getCL(int list_cause, int list_consequence, String ratio) {
		String chosen_query = query_get_cls;
		if(!ratio.equals("")) chosen_query = query_get_cls_ratio.replaceAll("\\{\\{ratio\\}\\}", ratio);
		String processed_query = chosen_query.replaceAll("\\{\\{list_cause\\}\\}", ""+list_cause)
				.replaceAll("\\{\\{list_consequence\\}\\}", ""+list_consequence)
				.replaceAll("\\{\\{script\\}\\}", script_get_cls)
				.replaceAll("\\{\\{origin\\}\\}", ""+Magnetization.origin)
				.replaceAll("\\{\\{scale\\}\\}", ""+Magnetization.scale)
				.replaceAll("\\{\\{decay\\}\\}", ""+Magnetization.decay)
				.replaceAll("\\{\\{limitX\\}\\}", ""+Magnetization.limitX)
				.replaceAll("\\{\\{limitY\\}\\}", ""+Magnetization.limitY);
		//
		CL resultInJava = operationsInJava.getCL(list_cause, list_consequence, ratio);
		if(resultInJava != null) return resultInJava;
		else return JSONManipulation.fromJSONToCL(
				getJSONFromResponse(
				Main.client.searchQuery(Main.indexCL, processed_query, 1)), false);
	}

	public JSONArray getCLs(int list_cause, int list_consequence) {
		String processed_query = query_get_cls.replaceAll("\\{\\{list_cause\\}\\}", ""+list_cause)
				.replaceAll("\\{\\{list_consequence\\}\\}", ""+list_consequence)
				.replaceAll("\\{\\{script\\}\\}", script_get_cls)
				.replaceAll("\\{\\{origin\\}\\}", ""+Magnetization.origin)
				.replaceAll("\\{\\{scale\\}\\}", ""+Magnetization.scale)
				.replaceAll("\\{\\{decay\\}\\}", ""+Magnetization.decay)
				.replaceAll("\\{\\{limitX\\}\\}", ""+Magnetization.limitX)
				.replaceAll("\\{\\{limitY\\}\\}", ""+Magnetization.limitY);
		/*
		 * we sort results from java first in a treemap that we'll reuse for results of db just after
		 * so that we can sort them all together after
		 */
		TreeMap<Double, CL> sortedMap = new TreeMap<>(Comparator.reverseOrder());
		JSONArray resultsInJava = operationsInJava.getCLs(list_cause, list_consequence);
		for(int i=0; i<resultsInJava.length(); i++) {
			JSONObject jo = resultsInJava.getJSONObject(i);
			double score = JSONManipulation.extractScore(jo);
			CL cl = JSONManipulation.fromJSONToCL(JSONManipulation.extractSource(jo), true);
			sortedMap.put(score, cl);
		}
		/*
		 * in db now
		 */
		JSONArray cls_result = 
				JSONManipulation.extractResults(
				getJSONFromResponse(
				Main.client.searchQuery(Main.indexCL, processed_query, -1)));
		//
		for(int i=0; i<cls_result.length(); i++) {
			JSONObject jo = cls_result.getJSONObject(i);
			double score = JSONManipulation.extractScore(jo);
			CL cl = JSONManipulation.fromJSONToCL(JSONManipulation.extractSource(jo), true);
			//we avoid duplicates
			if(!CLsTreeMapContains(sortedMap, cl)) {
				sortedMap.put(score, cl);
			}
		}
		/*
		 * now we transform in json array
		 */
		JSONArray cls = new JSONArray();
		for(Entry<Double, CL> entry : sortedMap.entrySet()) {
			cls.put(JSONManipulation.fromCLToJSON(entry.getValue()));
		}
		//
		return cls;
	}
	
	private boolean CLsTreeMapContains(TreeMap<Double, CL> tm, CL cl) {
		boolean contains = false;
		for(Entry<Double, CL> entry : tm.entrySet()) {
			if(entry.getValue().getId() == cl.getId()) {
				contains = true;
				break;
			}
		}
		return contains;
	}
	
	public Ensemble getEnsemble(int id) {
		if(id == -1) return null;
		String processed_query = query_get_id.replaceAll("\\{\\{id\\}\\}", ""+id);
		//
		Ensemble resultInJava = operationsInJava.getEnsemble(id);
		JSONObject jo = getJSONFromResponse(
				Main.client.searchQuery(Main.indexEnsemble, processed_query, 1));
		//
		if(resultInJava != null) return resultInJava;
		else return JSONManipulation.fromJSONToEnsemble(jo);
	}
	
	public Path getPathFromEmId(int id) {
		if(id == -1) return null;
		String processed_query = query_get_em_id.replaceAll("\\{\\{id\\}\\}", ""+id);
		//
		Path resultInJava = operationsInJava.getPathFromEmId(id);
		if(resultInJava != null) return resultInJava;
		else return JSONManipulation.fromJSONToPath(
				getJSONFromResponse(Main.client.searchQuery(Main.indexPath, processed_query, 1)));
	}
	
	public List getList(int id) {
		if(id == -1) return null;
		String processed_query = query_get_id.replaceAll("\\{\\{id\\}\\}", ""+id);
		//
		List resultInJava = operationsInJava.getList(id);
		if(resultInJava != null) return resultInJava;
		else return JSONManipulation.fromJSONToList(
				getJSONFromResponse(
				Main.client.searchQuery(Main.indexList, processed_query, 1)));
	}

	/*
	 * note that here the script painless doesn't return a boolean in a filter but a score in a function_score
	 * simply because we need to access the elements which is a non aggregated field
	 * 	meaning that if we access it with array[i] different nested fields won't be sorted in same order
	 * 	so we need to access it through params._source which is not available in filter mode
	 */
	public boolean isNewLink(int id_element) {
		String processed_query = query_is_new_link.replaceAll("\\{\\{id_element\\}\\}", ""+id_element)
				.replaceAll("\\{\\{script\\}\\}", script_is_new_link);
		/*
		 * here the query returns a score of 0 if the link of the element is != -1 or 1 in the other case
		 */
		boolean resultInJava = operationsInJava.isNewLink(id_element);
		if(!resultInJava) return resultInJava;
		else return (
					JSONManipulation.extractScore(
					JSONManipulation.extractFirstResult(
					getJSONFromResponse(
					Main.client.searchQuery(Main.indexEnsemble, processed_query, 1)))) 
					== 1.0
				);
	}
	
	/*
	 * 
	 */
	
	public void addChargesElement(ArrayList<UpdateChargeElement> chargesToRegister, ArrayList<Ensemble> ensemblesToRegister) {
		operationsInJava.addChargesElement(chargesToRegister, ensemblesToRegister);
		if(chargesToRegister.size() > 0) {
			//for ensembles
			String ids_elements = "[";
			String charges = "[";
			String ids_ensembles_escape = "[";
			//for paths
			String ids_charges = "[";
			//we create the concatenated strings
			for(UpdateChargeElement uc : chargesToRegister) {
				ids_elements += uc.id_element+", ";
				charges += "{\"id\":"+uc.charge.getId()+", \"sign\":"+uc.charge.getSign()+"}, ";
				//for paths
				ids_charges += uc.charge.getId()+", ";
			}
			/*
			 * we will escape the ensemble we just registered in the queries to update charges
			 * because if they are new then they already got the charges
			 * and since updating is asynchronous we need to escape them to avoid any conflict in db
			 */
			for(Ensemble e : ensemblesToRegister) {
				ids_ensembles_escape += e.getId()+", ";
			}
			//we end the strings
			ids_elements = ids_elements.substring(0, ids_elements.length()-2);
			charges = charges.substring(0, charges.length()-2);
			ids_ensembles_escape = ids_ensembles_escape.substring(0, ids_ensembles_escape.length()-2);
			//for paths
			ids_charges = ids_charges.substring(0, ids_charges.length()-2);
			//close the strings
			ids_elements += "]";
			charges += "]";
			//for paths
			ids_charges += "]";
			ids_ensembles_escape += "]";
			//we update
			addChargesEnsemble(ids_elements, charges, ids_ensembles_escape);
	        addChargesPath(ids_elements, ids_charges, ids_ensembles_escape);
		}
	}

	private void addChargesEnsemble(String ids_elements, String charges, String ids_ensembles_escape) {
		String processed_query = query_add_charge_ensemble.replaceAll("\\{\\{ids_elements\\}\\}", ""+ids_elements)
				.replaceAll("\\{\\{script\\}\\}", script_add_charge_ensemble)
				.replaceAll("\\{\\{ids_ensembles_escape\\}\\}", ids_ensembles_escape)
				.replaceAll("\\{\\{charges\\}\\}", charges);
		//
		Logs.log(processed_query);
		Logs.close_log();
		//
		Main.client.updateQuery(Main.indexEnsemble, processed_query);
	}

	private void addChargesPath(String ids_elements, String ids_charges, String ids_ensembles_escape) {
		String processed_query = query_add_charge_path.replaceAll("\\{\\{ids_elements\\}\\}", ids_elements)
				.replaceAll("\\{\\{script\\}\\}", script_add_charge_path)
				.replaceAll("\\{\\{ids_ensembles_escape\\}\\}", ids_ensembles_escape)
				.replaceAll("\\{\\{ids_charges\\}\\}", ids_charges);
		//
		Main.client.updateQuery(Main.indexPath, processed_query);
	}
	
	public void addChargesCL(ArrayList<UpdateChargeCL> chargesToRegister) {
		operationsInJava.addChargesCL(chargesToRegister);
		if(chargesToRegister.size() > 0) {
			//for cls
			String ids_cls = "[";
			String charges = "[";
			//we create the concatenated strings
			for(UpdateChargeCL uc : chargesToRegister) {
				ids_cls += uc.cl_id+", ";
				charges += "{\"id\":"+uc.charge.getId()+", \"sign\":"+uc.charge.getSign()+"}, ";
			}
			//we end the strings
			ids_cls = ids_cls.substring(0, ids_cls.length()-2);
			charges = charges.substring(0, charges.length()-2);
			//
			ids_cls += "]";
			charges += "]";
			//we update
	        addChargesCLs(ids_cls, charges);
		}
	}

	private void addChargesCLs(String ids_cls, String charges) {
		String processed_query = query_add_charge_cl.replaceAll("\\{\\{ids_cls\\}\\}", ""+ids_cls)
				.replaceAll("\\{\\{script\\}\\}", script_add_charge_cl)
				.replaceAll("\\{\\{charges\\}\\}", charges);
		//
		Main.client.updateQuery(Main.indexCL, processed_query);
	}
	
	public void addElementsList(ArrayList<UpdateElementList> elementsToRegisterList) {
		operationsInJava.addElementsList(elementsToRegisterList);
		if(elementsToRegisterList.size() > 0) {
			//for listd
			String lists = "[";
			String ids_elements = "[";
			String txts_elements = "[";
			//we create the concatenated strings
			for(UpdateElementList ue : elementsToRegisterList) {
				lists += ue.list+", ";
				ids_elements += ue.element_id+", ";
				txts_elements += "\""+ue.element_txt+"\", ";
			}
			//we end the strings
			lists = lists.substring(0, lists.length()-2);
			ids_elements = ids_elements.substring(0, ids_elements.length()-2);
			txts_elements = txts_elements.substring(0, txts_elements.length()-2);
			//
			lists += "]";
			ids_elements += "]";
			txts_elements += "]";
			//we update
	        addElementsLists(lists, ids_elements, txts_elements);
		}
	}

	private void addElementsLists(String lists, String ids_elements, String txts_elements) {
		String processed_query = query_add_element_list.replaceAll("\\{\\{ids_elements\\}\\}", ""+ids_elements)
				.replaceAll("\\{\\{script\\}\\}", script_add_element_list)
				.replaceAll("\\{\\{txts_elements\\}\\}", txts_elements)
				.replaceAll("\\{\\{lists\\}\\}", lists);
		//
		Main.client.updateQuery(Main.indexList, processed_query);
	}
	
	public void addLinkElements(ArrayList<Element> linksToUpdateElements, ArrayList<Ensemble> ensemblesToRegister) {
		operationsInJava.addLinkElements(linksToUpdateElements, ensemblesToRegister);
		if(linksToUpdateElements.size() > 0) {
			//for listd
			String ids_elements = "[";
			String elements_pointed = "[";
			String lists_pointed = "[";
			String ids_ensembles_escape = "[";
			/*
			 * we will escape the ensemble we just registered in the queries to update charges
			 * because if they are new then they already got the charges
			 * and since updating is asynchronous we need to escape them to avoid any conflict in db
			 */
			for(Ensemble e : ensemblesToRegister) {
				ids_ensembles_escape += e.getId()+", ";
			}
			//we create the concatenated strings
			for(Element e : linksToUpdateElements) {
				ids_elements += e.getId()+", ";
				elements_pointed += e.getElement_pointed()+", ";
				lists_pointed += e.getList_pointed()+", ";
			}
			//we end the strings
			if(ensemblesToRegister.size() > 0) {
				ids_ensembles_escape = ids_ensembles_escape.substring(0, ids_ensembles_escape.length()-2);
			}
			ids_elements = ids_elements.substring(0, ids_elements.length()-2);
			elements_pointed = elements_pointed.substring(0, elements_pointed.length()-2);
			lists_pointed = lists_pointed.substring(0, lists_pointed.length()-2);
			//
			ids_elements += "]";
			elements_pointed += "]";
			lists_pointed += "]";
			ids_ensembles_escape += "]";
			//we update
	        addLinkElements(ids_elements, elements_pointed, lists_pointed, ids_ensembles_escape);
		}
	}

	private void addLinkElements(String ids_elements, String elements_pointed, String lists_pointed, String ids_ensembles_escape) {
		String processed_query = query_add_links_elements.replaceAll("\\{\\{ids_elements\\}\\}", ""+ids_elements)
				.replaceAll("\\{\\{ids_ensembles_escape\\}\\}", ids_ensembles_escape)
				.replaceAll("\\{\\{script\\}\\}", script_add_links_elements)
				.replaceAll("\\{\\{elements_pointed\\}\\}", elements_pointed)
				.replaceAll("\\{\\{lists_pointed\\}\\}", lists_pointed);
		//
		Main.client.updateQuery(Main.indexEnsemble, processed_query);
	}
	
	/*
	 * 
	 */
	
	public JSONArray getPathsForVisualization(int size) {
		int end_id = getMaxIdEnsemble();
		int start_id = Math.max(-1, end_id-size);
		String processed_query = query_get_el_range_visualization.replaceAll("\\{\\{start_id\\}\\}", ""+start_id)
				.replaceAll("\\{\\{end_id\\}\\}", ""+end_id);
		//in java
		JSONArray resultsInJava = operationsInJava.getPathsForVisualization(size);
		//in db
		JSONArray results = 
				JSONManipulation.extractResults(
				getJSONFromResponse(
				Main.client.searchQuery(Main.indexPath, processed_query, size)));
		//cleaning results of db
		JSONArray returns = new JSONArray();
		for(int i=0; i<results.length(); i++) {
			JSONObject path_jo = JSONManipulation.extractSource(results.getJSONObject(i));
			returns.put(path_jo);
		}
		//
		for(int i=0; i<resultsInJava.length(); i++) {
			JSONObject path_jo = resultsInJava.getJSONObject(i);
			boolean contained = false;
			for(int j=0; j<returns.length(); j++) {
				if(returns.getJSONObject(j).getInt("id") == path_jo.getInt("id")) {
					returns.put(j, path_jo);
					contained = true;
					break;
				}
			}
			if(!contained) {
				returns.put(path_jo);
			}
		}
		//
		return returns;
	}
	
	/*
	 * 
	 */
	
	public String encodingUTF8(String s) {
		byte[] utf8Bytes;
		try {
			utf8Bytes = s.getBytes("ISO-8859-1");
			String utf8Text = new String(utf8Bytes, "UTF-8");
			return utf8Text;
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public JSONObject getJSONFromResponse(Response response) {
		JSONObject jo = null;
		try {
			jo = new JSONObject(
					encodingUTF8(
						EntityUtils.toString(
							response
							.getEntity()
						)
					)
				);
		} catch (JSONException | ParseException | IOException e) {
			e.printStackTrace();
		}
		return jo;
	}
	
	public PathResult magnetize(Element element, Magnetization.Type type, boolean strict, BoostWords boost_words) {
		//on cache in java
		PathResult resultInJava = this.operationsInJava.magnetize(element, type, strict, boost_words);
		//in db + on present (in java)
		PathResult resultInDB = Magnetization.magnetize(element, type, strict, boost_words);
		//we take the maximum result
		if(resultInJava.getScore() > resultInDB.getScore()) {
			return resultInJava;
		}
		else {
			return resultInDB;
		}
	}
	
	/*
	 * 
	 */

	public OperationsInJava getOperationsInJava() {
		return operationsInJava;
	}

	public void setOperationsInJava(OperationsInJava operationsInJava) {
		this.operationsInJava = operationsInJava;
	}
	
}
