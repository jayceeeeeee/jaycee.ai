package magnetization.tools;

import java.util.ArrayList;
import java.util.Map.Entry;

import db.cache.CacheIndex;
import db.structure.Element;
import db.structure.Path;
import db.structure.Path.ElementPath;
import exceptions.NoComparingForSubconsciousMagnetizationException;
import logs.Logs;
import magnetization.Magnetization;
import main.Main;
import tools.scriptspainless.magnetization_consciousness;
import tools.scriptspainless.magnetization_subconsciousness;

public class MagnetizationInJava {
	
	protected Element element;
	protected BoostWords boost_words;
	private Magnetization.Type type;
	private boolean strict;
	/*
	 * 
	 */
	protected double score = 0.0;
	protected Path resultPath = null;
	protected ParamsInJava params;
	protected ArrayList<Integer> ids_escaped_paths = new ArrayList<Integer>();
	
	/*
	 * only useful for magnetizationOnpresent
	 */
	public MagnetizationInJava(Element element, BoostWords boost_words) {
		this.setElement(element);
		this.setBoost_words(boost_words);
		//
		noComparingForSubconsciousMagnetizationException();
	}
	
	/*
	 * for all magnetization types on cache
	 */
	public MagnetizationInJava(Element element, BoostWords boost_words, Magnetization.Type type, boolean strict) {
		this.setElement(element);
		this.setBoost_words(boost_words);
		this.setType(type);
		this.setStrict(strict);
	}
	
	public void start() {
		Logs.log("we start magnetizations in java, type: "+type+", element: "+element.getContent());
		//
		CacheIndex<Integer, Path> cachePath = Main.operations.getOperationsInJava().getCachePath();
		double score_tmp = 0.0;
		//
		for(Entry<Integer, Path> entry : cachePath.entrySet()) {
			Path path = entry.getValue();
			/*
			 * note that we have to stack the ids of paths we want to escape here and not later in the Magnetization.java file
			 * because the threads of caching can remove the cached paths in between so we might miss one
			 */
			ids_escaped_paths.add(path.getId());
			/*
			 * execute the equivalent of the regexp query
			 * just checking if we match the element in the comparing (excluding the future)
			 */
			//
			Logs.log("we start a magnetization in java of: "+element.getContent()+", in: "+path.getEmTxt());
			//
			if(match_element(path)) {
				Logs.log("we found it");
				/*
				 * create the parameters of the variable doc[] that will contain all the information we need in a Path for the query
				 * this is here that we should cut the exceptions (future)
				 */
				params = createParams(path);
				//execute the magnetization script in java and compute the score to return
				if(type == Magnetization.Type.SUBCONSCIOUS) {
					Logs.log("we start subconscious magnetization");
					//
					score_tmp = magnetization_subconsciousness.calculate(path, params);
					//
					Logs.close_log();
				}
				else {
					Logs.log("we start conscious magnetization");
					//
					score_tmp = magnetization_consciousness.calculate(path, params);
					//
					Logs.close_log();
				}
				//the result path to return
				if(score_tmp >= score) {
					score = score_tmp;
					resultPath = path;
				}
				//
				Logs.close_log();
			}
			//else we let path to null
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}
	
	private boolean match_element(Path path) {
		boolean result = false;
		//
		if(type != Magnetization.Type.ELEMENTS) {
			result = path.getEmTxt().contains(element.getContent());
		}
		else {
			for(ElementPath el : path.getEmElements()) {
				/*
				 * if the ensemble contains the element we try to magnetize we don't even try to find it elsewhere in the ensemble
				 * we escape the whole path
				 * like in the ES query
				 */
				if(el.getId() == element.getId()) {
					result = false;
					break;
				}
				/*
				 * if we find the element
				 */
				if(
						el.getContent().equals(element.getContent()) 
						|| 
						(
							!strict && 
							el.getContent().length() > element.getContent().length() && 
							el.getContent().substring(0, element.getContent().length()).equals(element.getContent())
						)
					) {
					//
					result = true;
					break;
				}
			}
		}
		//
		return result;
	}

	private ParamsInJava createParams(Path path) {
		ParamsInJava params = new ParamsInJava();
		//
		params.setBoost_words(boost_words);
		params.setEl_max_charge(path.getElMaxCharge());
		params.setEm_max_charge(path.getEmMaxCharge());
		params.setElement(element.getContent());
		params.setEm_charges(new ArrayList<Integer>(path.getCharges()));
		params.setTxt(path.getTxt());
		params.setLeft_txt(path.getElTxt());
		//
		return params;
	}
	
	/*
	 * 
	 */
	
	private void noComparingForSubconsciousMagnetizationException() {
		try {
			if(Main.consciousness == null || Main.consciousness.getComparing() == null || boost_words.getBoost_array().size() == 0) throw new NoComparingForSubconsciousMagnetizationException();
		}
		catch (NoComparingForSubconsciousMagnetizationException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	public Element getElement() {
		return element;
	}

	public void setElement(Element element) {
		this.element = element;
	}

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	public Path getResultPath() {
		return resultPath;
	}

	public void setResultPath(Path resultPath) {
		this.resultPath = resultPath;
	}

	public BoostWords getBoost_words() {
		return boost_words;
	}

	public void setBoost_words(BoostWords boost_words) {
		this.boost_words = boost_words;
	}

	public ParamsInJava getParams() {
		return params;
	}

	public void setParams(ParamsInJava params) {
		this.params = params;
	}

	public ArrayList<Integer> getIds_escaped_paths() {
		return ids_escaped_paths;
	}

	public void setIds_escaped_paths(ArrayList<Integer> ids_escaped_paths) {
		this.ids_escaped_paths = ids_escaped_paths;
	}

	public Magnetization.Type getType() {
		return type;
	}

	public void setType(Magnetization.Type type) {
		this.type = type;
	}

	public boolean isStrict() {
		return strict;
	}

	public void setStrict(boolean strict) {
		this.strict = strict;
	}
	
}
