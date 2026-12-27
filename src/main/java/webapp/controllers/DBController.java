package webapp.controllers;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import db.operations.JSONManipulation;
import db.structure.Ensemble;
import db.structure.List;
import main.Main;

@RestController
@RequestMapping("/api/db")
public class DBController {

	@GetMapping("/timeline")
	public String getTimeline(@RequestParam int size) {
    	//the ensembles
		JSONArray ensembles = addEnsemblesInfos(Main.operations.getPathsForVisualization(size));
		//
		return ensembles.toString();
	}

	@GetMapping("/ensemble")
	public String getEnsemble(@RequestParam int id) {
		JSONObject jo = new JSONObject();
		//
		Ensemble ensemble = Main.operations.getEnsemble(id);
		JSONObject ensemble_jo = JSONManipulation.fromEnsembleToJSON(ensemble);
		JSONArray elements_jo = ensemble_jo.getJSONArray("elements");
		//add the entire lists pointed to the elements
		elements_jo = getListsPointedElements(ensemble, elements_jo);
		//add the ccs / cls of the ensemble (array of array of cls -> array of cls for each cc)
		JSONArray cls_jo = getCCsEnsemble(ensemble);
		//
		jo.put("id", id);
		jo.put("elements", elements_jo);
		jo.put("ccs", cls_jo);
		//
		return jo.toString();
	}
	
	/*
	 * 
	 */
    
	private JSONArray addEnsemblesInfos(JSONArray paths) {
		JSONArray results = new JSONArray();
		for(int i=0; i<paths.length(); i++) {
			JSONObject path = paths.getJSONObject(i);
			int em_id = path.getInt("ensemble_middle.id");
			JSONObject ensemble = JSONManipulation.fromEnsembleToJSON(Main.operations.getEnsemble(em_id));
			JSONArray elements = ensemble.getJSONArray("elements");
			path.put("ensemble_middle.elements", elements);
			results.put(path);
		}
		return results;
	}
	
	private JSONArray getListsPointedElements(Ensemble ensemble, JSONArray elements_jo) {
		//for each element
		for(int i=0; i<ensemble.size(); i++) {
			//get the list pointed of the element entirely
			int list_pointed_id = ensemble.get(i).getList_pointed();
			int element_pointed_id = ensemble.get(i).getElement_pointed();
			int cross_element = -1;
			JSONArray list_pointed_elements = new JSONArray();
			//we get the list and search for the cross element indice
			if(list_pointed_id != -1) {
				//we get the list
				List list_pointed_o = Main.operations.getList(list_pointed_id);
				JSONObject list_pointed_jo = JSONManipulation.fromListToJSON(list_pointed_o);
				list_pointed_elements = list_pointed_jo.getJSONArray("elements.txt");
				//search for cross element
				for(int j=0; j<list_pointed_o.getIds().size(); j++) {
					if(list_pointed_o.getIds().get(j) == element_pointed_id) {
						cross_element = j;
					}
				}
			}
			JSONObject element_jo = elements_jo.getJSONObject(i);
			//add the properties to the json of the element
			element_jo.put("list_pointed_elements", list_pointed_elements);
			element_jo.put("cross_element", cross_element);
			//update the initial json (array of elements) (no need to remove because it will override)
			elements_jo.put(i, element_jo);
		}
		//
		return elements_jo;
	}
	
	private JSONArray getCCsEnsemble(Ensemble ensemble) {
		JSONArray ccs = new JSONArray();
		//so for each cause
		for(int j=0; j<ensemble.size(); j++) {
			int list_cause = ensemble.get(j).getList();
			//for each consequence
			for (int i=j+1; i<ensemble.size(); i++) {
				int list_consequence = ensemble.get(i).getList();
				//here the cls will already be sorted by the query
				JSONArray cls = Main.operations.getCLs(list_cause, list_consequence);
				if(cls.length() > 0) {
					ccs.put(cls);
				}
			}
		}
		//
		return ccs;
	}
	
}
