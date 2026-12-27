package db.cache;

import java.util.ArrayList;
import java.util.Map.Entry;

import org.json.JSONArray;
import org.json.JSONObject;

import db.operations.JSONManipulation;
import db.structure.CL;
import db.structure.Charge;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.List;
import db.structure.Path;
import db.structure.Path.ElementPath;
import db.structure.Path.PathResult;
import magnetization.Magnetization;
import magnetization.tools.BoostWords;
import magnetization.tools.MagnetizationInJava;
import register.tools.BulkRegister.UpdateChargeCL;
import register.tools.BulkRegister.UpdateChargeElement;
import register.tools.BulkRegister.UpdateElementList;
import tools.CopyObjects;

/*
 * IMPORTANT NOTE: the magnetization operation is not done here but in MagnetizationInJava
 * event if it follows the same principle of caching
 */

public class OperationsInJava implements OperationsFunctions {
	
	public static boolean activate_cache = true;

	/*
	 * our cache for all our indexes
	 * Integer = id of each corresponding json doc / java object
	 * 
	 * cache will be used to perform queries faster without having to refresh the db
	 */
	private CacheIndex<Integer, Path> cachePath = new CacheIndex<Integer, Path>();
	private CacheIndex<Integer, Ensemble> cacheEnsemble = new CacheIndex<Integer, Ensemble>();
	private CacheIndex<Integer, List> cacheList = new CacheIndex<Integer, List>();
	private CacheIndex<Integer, CL> cacheCL = new CacheIndex<Integer, CL>();
	
	public OperationsInJava() {
		
	}
	
	public void updateCache(ArrayList<Path> paths, ArrayList<Ensemble> ensembles, ArrayList<List> lists, ArrayList<CL> cls) {
		if(activate_cache) {
			for(Path p : paths) {
				cachePath.put(p.getId(), CopyObjects.copyObjectPath(p));
			}
			for(Ensemble e : ensembles) {
				cacheEnsemble.put(e.getId(), CopyObjects.copyArrayListEnsemble(e));
			}
			for(List l : lists) {
				cacheList.put(l.getId(), CopyObjects.copyObjectList(l));
			}
			for(CL c : cls) {
				cacheCL.put(c.getId(), CopyObjects.copyObjectCl(c));
			}
		}
	}

	@Override
	public int getMaxIdPath() {
		int max_id = 0;
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path p = entry.getValue();
			//
			if(p.getId() > max_id) max_id = p.getId();
		}
		return max_id;
	}

	@Override
	public int getMaxIdEnsemble() {
		int max_id = 0;
		for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
			Ensemble e = entry.getValue();
			//
			if(e.getId() > max_id) max_id = e.getId();
		}
		return max_id;
	}

	@Override
	public int getMaxIdElement() {
		int max_id = 0;
		for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
			Ensemble e = entry.getValue();
			for(Element el : e) {
				if(el.getId() > max_id) max_id = el.getId();
			}
		}
		return max_id;
	}

	@Override
	public int getMaxIdCharge() {
		int max_id = 0;
		for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
			Ensemble e = entry.getValue();
			for(Element el : e) {
				if(el.getCharges() != null) {
					for(Charge c : el.getCharges()) {
						if(c.getId() > max_id) max_id = c.getId();
					}
				}
			}
		}
		for(Entry<Integer, CL> entry : cacheCL.entrySet()) {
			CL cl = entry.getValue();
			if(cl.getCharges() != null) {
				for(Charge c : cl.getCharges()) {
					if(c.getId() > max_id) max_id = c.getId();
				}
			}
		}
		return max_id;
	}

	@Override
	public int getMaxIdCL() {
		int max_id = 0;
		for(Entry<Integer, CL> entry : cacheCL.entrySet()) {
			CL cl = entry.getValue();
			//
			if(cl.getId() > max_id) max_id = cl.getId();
		}
		return max_id;
	}

	@Override
	public int getMaxIdList() {
		int max_id = 0;
		for(Entry<Integer, List> entry : cacheList.entrySet()) {
			List l = entry.getValue();
			//
			if(l.getId() > max_id) max_id = l.getId();
		}
		return max_id;
	}

	@Override
	public int getMaxEmId() {
		int max_id = 0;
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path p = entry.getValue();
			//
			if(p.getEmId() > max_id) max_id = p.getEmId();
		}
		return max_id;
	}

	@Override
	public Path isNewEnsemble(int id_el, String txt_em, String aggregated_elements) {
		Path result = null;
		aggregated_elements = aggregated_elements.substring(1, aggregated_elements.length()-1);
		String[] aggregated_elements_array = aggregated_elements.split(",");
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path p = entry.getValue();
			//
			if(p.getElId() == id_el && p.getEmTxt().equals(txt_em) && p.getEmAggregatedElmts().size() == aggregated_elements_array.length) {
				boolean corresponding = true;
				for(String agg_el : aggregated_elements_array) {
					if(!p.getEmAggregatedElmts().containsKey(agg_el)) {
						corresponding = false;
						break;
					}
				}
				if(corresponding) {
					result = p;
					break;
				}
			}
		}
		return CopyObjects.copyObjectPath(result);
	}

	@Override
	public CL getCL(int list_cause, int list_consequence) {
		return getCL(list_cause, list_consequence, "");
	}

	@Override
	public CL getCL(int list_cause, int list_consequence, String ratio) {
		CL result = null;
		double max_score = 0.0;
		for(Entry<Integer, CL> entry : cacheCL.entrySet()) {
			CL cl = entry.getValue();
			//
			if(cl.getList_cause() == list_cause && cl.getList_consequence() == list_consequence && (ratio.equals("") || ratio.equals(cl.getRatio()))) {
				double score = 0.0;
				boolean filtered = (cl.getMaxCharge() <= Magnetization.origin-Magnetization.limitX);
				if(filtered) score = cl.getCharges().size()*Magnetization.limitY; 
				else { 
					for (int i=0; i<cl.getCharges().size(); i++) {
						score += cl.getCharges().get(i).getId() * Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((cl.getCharges().get(i).getId() - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
					}
				}
				score = 1 / (1 + Math.exp(-score));
				if(score > max_score) {
					max_score = score;
					result = cl;
				}
			}
		}
		return CopyObjects.copyObjectCl(result);
	}

	@Override
	public JSONArray getCLs(int list_cause, int list_consequence) {
		JSONArray result = new JSONArray();
		for(Entry<Integer, CL> entry : cacheCL.entrySet()) {
			CL cl = entry.getValue();
			//
			if(cl.getList_cause() == list_cause && cl.getList_consequence() == list_consequence) {
				double score = 0.0;
				boolean filtered = (cl.getMaxCharge() <= Magnetization.origin-Magnetization.limitX);
				if(filtered) score = cl.getCharges().size()*Magnetization.limitY; 
				else { 
					for (int i=0; i<cl.getCharges().size(); i++) {
						score += cl.getCharges().get(i).getId() * Math.max(Magnetization.limitY, Math.exp(-Math.log(2) * Math.abs((cl.getCharges().get(i).getId() - Magnetization.origin) / Magnetization.scale) * Magnetization.decay));
					}
				}
				//score uses a sigmoid function to be positive
				score = 1 / (1 + Math.exp(-score));
				//we put to the array (no need to sort here, it's done in Operations.java)
				JSONObject cl_jo = new JSONObject();
				cl_jo.put("_score", entry.getKey());
				cl_jo.put("_source", JSONManipulation.fromCLToJSON(entry.getValue()));
				result.put(cl_jo);
			}
		}
		//
		return result;
	}

	@Override
	public Ensemble getEnsemble(int id) {
		Ensemble result = null;
		for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
			Ensemble e = entry.getValue();
			//
			if(e.getId() == id) {
				result = e;
				break;
			}
		}
		return CopyObjects.copyArrayListEnsemble(result);
	}

	@Override
	public Path getPathFromEmId(int id) {
		Path result = null;
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path p = entry.getValue();
			//
			if(p.getEmId() == id) {
				result = p;
				break;
			}
		}
		return CopyObjects.copyObjectPath(result);
	}

	@Override
	public List getList(int id) {
		List result = null;
		for(Entry<Integer, List> entry : cacheList.entrySet()) {
			List l = entry.getValue();
			//
			if(l.getId() == id) {
				result = l;
				break;
			}
		}
		return CopyObjects.copyObjectList(result);
	}

	@Override
	public boolean isNewLink(int id_element) {
		boolean result = true;
		outerLoop:
		for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
			Ensemble e = entry.getValue();
			for(Element el : e) {
				if(el.getId() == id_element) {
					if(el.getElement_pointed() != -1) {
						result = false;
					}
					break outerLoop;
				}
			}
		}
		return result;
	}

	@Override
	public void addChargesElement(ArrayList<UpdateChargeElement> chargesToRegister, ArrayList<Ensemble> ensemblesToRegister) {
		if(chargesToRegister.size() > 0) {
			/*
			 * add charges ensembles
			 */
			for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
				Ensemble e = entry.getValue();
				//
				boolean escaped = false;
				for(Ensemble e_escape : ensemblesToRegister) {
					if(e_escape.getId() == e.getId()) {
						escaped = true;
					}
				}
				//
				if(!escaped) {
					for(Element el : e) {
						for(UpdateChargeElement uce : chargesToRegister) {
							if(uce.id_element == el.getId()) {
								el.getCharges().add(uce.charge);
								break;
							}
						}
					}
				}
			}
			/*
			 * add charges path
			 */
			for(Entry<Integer, Path> entry : cachePath.entrySet()) {
				Path p = entry.getValue();
				//
				boolean em_escaped = false;
				boolean el_escaped = false;
				for(Ensemble e_escape : ensemblesToRegister) {
					if(e_escape.getId() == p.getEmId()) {
						em_escaped = true;
					}
					else if(e_escape.getId() == p.getElId()) {
						el_escaped = true;
					}
				}
				//
				if(!em_escaped || !el_escaped) {
					for(UpdateChargeElement uce : chargesToRegister) {
						/*
						 * for em
						 */
						boolean found_in_em = false;
						if(!em_escaped) {
							for(ElementPath ep : p.getEmElements()) {
								if(ep.getId() == uce.id_element) {
									p.getEmAggregatedElmts().get(ep.getKeyAggregated()).add(uce.charge.getId());
									p.getCharges().add(uce.charge.getId());
									if(uce.charge.getId() > p.getEmMaxCharge()) p.setEmMaxCharge(uce.charge.getId());
									found_in_em = true;
									break;
								}
							}
						}
						/*
						 * for el
						 */
						if(!found_in_em && !el_escaped) {
							for(ElementPath ep : p.getElElements()) {
								if(ep.getId() == uce.id_element) {
									p.getElAggregatedElmts().get(ep.getKeyAggregated()).add(uce.charge.getId());
									if(uce.charge.getId() > p.getElMaxCharge()) p.setElMaxCharge(uce.charge.getId());
									break;
								}
							}
						}
					}
				}
			}
		}
	}

	@Override
	public void addChargesCL(ArrayList<UpdateChargeCL> chargesToRegister) {
		for(UpdateChargeCL ucc : chargesToRegister) {
			for(Entry<Integer, CL> entry : cacheCL.entrySet()) {
				CL cl = entry.getValue();
				//
				if(cl.getId() == ucc.cl_id) {
					cl.getCharges().add(ucc.charge);
					break;
				}
			}
		}
	}

	@Override
	public void addElementsList(ArrayList<UpdateElementList> elementsToRegisterList) {
		for(UpdateElementList uel : elementsToRegisterList) {
			for(Entry<Integer, List> entry : cacheList.entrySet()) {
				List l = entry.getValue();
				//
				if(l.getId() == uel.list) {
					l.getIds().add(uel.element_id);
					l.getTxts().add(uel.element_txt);
					break;
				}
			}
		}
	}

	@Override
	public void addLinkElements(ArrayList<Element> linksToUpdateElements, ArrayList<Ensemble> ensemblesToRegister) {
		if(linksToUpdateElements.size() > 0) {
			for(Entry<Integer, Ensemble> entry : cacheEnsemble.entrySet()) {
				Ensemble e = entry.getValue();
				//
				boolean escaped = false;
				for(Ensemble e_escape : ensemblesToRegister) {
					if(e_escape.getId() == e.getId()) {
						escaped = true;
					}
				}
				//
				if(!escaped) {
					for(Element el : e) {
						for(Element el_new : linksToUpdateElements) {
							if(el_new.getId() == el.getId()) {
								el.setElement_pointed(el_new.getElement_pointed());
								el.setList_pointed(el_new.getList_pointed());
								break;
							}
						}
					}
				}
			}
		}
	}

	@Override
	public JSONArray getPathsForVisualization(int size) {
		JSONArray result = new JSONArray();
		int end_id = getMaxIdEnsemble();
		int start_id = Math.max(-1, end_id-size);
		//
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path p = entry.getValue();
			//(should be sorted already)
			if(p.getElId() >= start_id || p.getElId() <= end_id) {
				result.put(JSONManipulation.fromPathToJSON(p));
			}
		}
		//
		return result;
	}
	
	public PathResult magnetize(Element element, Magnetization.Type type, boolean strict, BoostWords boost_words) {
		MagnetizationInJava mij = new MagnetizationInJava(element, boost_words, type, strict);
		mij.start();
		return new PathResult(mij.getResultPath(), mij.getScore());
	}
	
	/*
	 * 
	 */
	
	public CacheIndex<Integer, Path> getCachePath(){
		return this.cachePath;
	}
	
	public void setCachePath(CacheIndex<Integer, Path> cachePath) {
		this.cachePath = cachePath;
	}
	
	public CacheIndex<Integer, Ensemble> getCacheEnsemble(){
		return this.cacheEnsemble;
	}
	
	public void setCacheEnsemble(CacheIndex<Integer, Ensemble> cacheEnsemble) {
		this.cacheEnsemble = cacheEnsemble;
	}
	
	public CacheIndex<Integer, List> getCacheList(){
		return this.cacheList;
	}
	
	public void setCacheList(CacheIndex<Integer, List> cacheList) {
		this.cacheList = cacheList;
	}
	
	public CacheIndex<Integer, CL> getCacheCL(){
		return this.cacheCL;
	}
	
	public void setCacheCL(CacheIndex<Integer, CL> cacheCL) {
		this.cacheCL = cacheCL;
	}

}
