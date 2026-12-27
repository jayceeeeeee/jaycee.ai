package db.operations;

import org.json.JSONArray;
import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import db.structure.CL;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import tools.CopyObjects;

public abstract class JSONManipulation {

	public static JSONArray extractResults(JSONObject jo) {
		return jo.getJSONObject("hits").getJSONArray("hits");
	}

	public static JSONObject extractFirstResult(JSONObject jo) {
		JSONArray results = extractResults(jo);
		if(results.length() > 0) return results.getJSONObject(0);
		else return null;		
	}

	public static double extractMaxScore(JSONObject jo) {
		return jo.getJSONObject("hits").getDouble("max_score");
	}

	public static JSONObject extractSource(JSONObject jo) {
		if(jo==null) return null;
		else return jo.getJSONObject("_source");
	}
	
	public static int extractTookValue(JSONObject jo) {
		return jo.getInt("took");
	}

	public static double extractScore(JSONObject jo) {
		return jo.getDouble("_score");
	}

	public static Path fromJSONToPath(JSONObject jo) {
		ObjectMapper mapper = new ObjectMapper();
		Path path = null;
		try {
			if(jo != null) {
				jo = extractFirstResult(jo);
				if(jo != null) path = mapper.readValue(extractSource(jo).toString(), Path.class);
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return path;
	}

	public static Path fromJSONToPathFake(JSONObject jo) {
		ObjectMapper mapper = new ObjectMapper();
		Path path = null;
		try {
			if(jo != null) {
				if(jo != null) path = mapper.readValue(jo.toString(), Path.class);
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return path;
	}

	public static Ensemble fromJSONToEnsemble(JSONObject jo) {
		ObjectMapper mapper = new ObjectMapper();
		Ensemble ensemble = null;
		try {
			JSONObject clean_jo = extractSource(extractFirstResult(jo));
			if(clean_jo == null) return null;
			else {
				String txt = clean_jo.getString("txt");
				int id = clean_jo.getInt("id");
				JSONArray elements = clean_jo.getJSONArray("elements");
				ensemble = mapper.readValue(elements.toString(), Ensemble.class);
				ensemble.setContent(txt);
				ensemble.setId(id);
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return ensemble;
	}

	public static Ensemble fromJSONToEnsembleFake(JSONObject jo) {
		ObjectMapper mapper = new ObjectMapper();
		Ensemble ensemble = null;
		try {
			JSONObject clean_jo = jo;
			if(clean_jo == null) return null;
			else {
				String txt = clean_jo.getString("txt");
				int id = clean_jo.getInt("id");
				JSONArray elements = clean_jo.getJSONArray("elements");
				ensemble = mapper.readValue(elements.toString(), Ensemble.class);
				ensemble.setContent(txt);
				ensemble.setId(id);
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return ensemble;
	}

	public static CL fromJSONToCL(JSONObject jo, boolean json_clean) {
		ObjectMapper mapper = new ObjectMapper();
		CL cl = null;
		try {
			JSONObject clean_jo = (json_clean) ? jo : extractSource(extractFirstResult(jo));
			if(clean_jo == null) return null;
			else {
				cl = mapper.readValue(clean_jo.toString(), CL.class);
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return cl;
	}

	public static CL fromJSONToCLFake(JSONObject jo) {
		CL cl = null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			cl = mapper.readValue(jo.toString(), CL.class);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return cl;
	}

	public static List fromJSONToList(JSONObject jo) {
		ObjectMapper mapper = new ObjectMapper();
		List list = null;
		try {
			if(jo != null) {
				jo = extractFirstResult(jo);
				if(jo != null) {
					list = mapper.readValue(extractSource(jo).toString(), List.class);
				}
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return list;
	}

	public static JSONObject fromEnsembleToJSON(Ensemble ensemble) {
		if(ensemble == null) return null;
		/*
		 * before registering an ensemble we make a copy and remove empty elements
		 * so that it doesn't get registered
		 * and also so we keep the initial ensemble untouched
		 */
		Ensemble ensembleCopy = CopyObjects.copyArrayListEnsemble(ensemble);
		for(int i=0; i<ensembleCopy.size(); i++) {
			if(ensembleCopy.get(i).getContent().equals("")) {
				ensembleCopy.remove(i);
				i--;
			}
		}
		//
		JSONObject jo = new JSONObject();
		ObjectMapper mapper = new ObjectMapper();
		//
		jo.put("id", ensembleCopy.getId());;
		jo.put("txt", ensembleCopy.getContent());
		//
		try {
			String json_elements = mapper.writeValueAsString(ensembleCopy);
			JSONArray elements = new JSONArray(json_elements);
			jo.put("elements", elements);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return jo;
	}

	public static JSONObject fromPathToJSON(Path path) {
		JSONObject jo = null;
		ObjectMapper mapper = new ObjectMapper();
		//
		try {
			String json_string = mapper.writeValueAsString(path);
			jo = new JSONObject(json_string);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return jo;
	}
	
	public static JSONObject fromCLToJSON(CL cl) {
		JSONObject jo = null;
		ObjectMapper mapper = new ObjectMapper();
		//
		try {
			String json_string = mapper.writeValueAsString(cl);
			jo = new JSONObject(json_string);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return jo;
	}
	
	public static JSONObject fromListToJSON(List list) {
		JSONObject jo = null;
		ObjectMapper mapper = new ObjectMapper();
		//
		try {
			String json_string = mapper.writeValueAsString(list);
			jo = new JSONObject(json_string);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		//
		return jo;
	}
	
}
