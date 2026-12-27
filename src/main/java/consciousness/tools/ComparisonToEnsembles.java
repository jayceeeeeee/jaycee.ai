package consciousness.tools;

import org.json.JSONObject;

import comparison.Comparison;
import consciousness.Compared;
import consciousness.Comparing;
import consciousness.Consciousness;
import db.operations.JSONManipulation;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import exceptions.NoOverlappingEInitFounException;
import logs.Logs;
import magnetization.Magnetization;
import main.Main;
import tools.ComputeImportance;
import tools.CopyObjects;
import tools.Overlapping;
import tools.PairType;
import tools.ReadFile;
import tools.PairType.Pair;


public class ComparisonToEnsembles {
	
	private Consciousness consciousness = null;
	private Comparison comparison = null;
	private Ensemble eInit = null;
	/*
	 * for ease of code
	 */
	private Comparing comparing;
	private Compared compared;
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		example2();
	}
	
	private static void example2() {
		Comparison comparison = new Comparison("bcdefx", "abcdef");
		comparison.start();
		Consciousness c = new Consciousness();
		c.setComparing(new Comparing());
		c.setCompared(new Compared());
		JSONObject el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/ensembles/compared_el.json"));
		JSONObject em_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/ensembles/compared_em.json"));
		JSONObject ep_1 = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/ensembles/ensemble_pointed_1.json"));
		JSONObject ep_2 = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/ensembles/ensemble_pointed_2.json"));
		JSONObject path_ep_1 = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/paths/path_ensemble_pointed_1.json"));
		JSONObject path_ep_2 = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_examples/example_2/paths/path_ensemble_pointed_2.json"));
		Ensemble el = JSONManipulation.fromJSONToEnsembleFake(el_jo);
		Ensemble em = JSONManipulation.fromJSONToEnsembleFake(em_jo);
		Main.init();
		Main.client.indexDocJson(Main.indexEnsemble, ep_1);
		Main.client.indexDocJson(Main.indexEnsemble, ep_2);
		Main.client.indexDocJson(Main.indexPath, path_ep_1);
		Main.client.indexDocJson(Main.indexPath, path_ep_2);
		Main.refresh_client();
		Path pathInit = new Path(el, em);
		Ensemble eInit = (pathInit != null) ? pathInit.pathToEnsemble() : null;
		c.getCompared().setPathInit(pathInit);
		Magnetization.limitY = 1;
		Magnetization.limitX = 0;
		//
		ComparisonToEnsembles cte = new ComparisonToEnsembles(comparison, c);
		cte.start();
		//
		System.out.println("Comparing: "+c.getComparing().size()+" elements");
		System.out.println(c.getComparing().get_logs_elements());
		System.out.println("Compared: "+c.getCompared().size()+" elements");
		System.out.println(c.getCompared().get_logs_elements());
		//printing ids/elements pointed
		System.out.println("\nids and elements pointed comparing");
		for(int i=0; i<c.getComparing().size(); i++) {
			System.out.print(c.getComparing().get(i).getContent()+"["+c.getComparing().get(i).getId()+"->"+c.getComparing().get(i).getElement_pointed()+"]-");
		}
		System.out.println("\nids and elements pointed compared");
		for(int i=0; i<c.getCompared().size(); i++) {
			System.out.print(c.getCompared().get(i).getContent()+"["+c.getCompared().get(i).getId()+"->"+c.getCompared().get(i).getElement_pointed()+"]-");
		}
		//System.out.println(c.getComparing().get(c.getComparing().size()-2).getElement_pointed());
		if(pathInit != null) {
			System.out.println("\n\nPathInit: "+eInit.size()+" elements");
			System.out.println(eInit.get_logs_elements());
		}
		//print importances
		System.out.println("\nImportances: size: "+c.getEmotionalImpactPairs().size());
		for(int i=0; i<c.getComparing().size(); i++) {
			System.out.print("-"+c.getEmotionalImpactPairs().get(i));
		}
		Main.close();
	}
	
	@SuppressWarnings("unused")
	private static void example1() {
		Comparison comparison = new Comparison("a b c d e f", "xxxxxa h i j k f elmnop");
		comparison.start();
		Consciousness c = new Consciousness();
		c.setComparing(new Comparing());
		c.setCompared(new Compared());
		Path pathInit = new Path();
		JSONObject em_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/comparisonToEnsembles_example/ensembles/compared_fullpath.json"));
		Ensemble em = JSONManipulation.fromJSONToEnsembleFake(em_jo);
		pathInit.setEm(em);
		Ensemble eInit = (pathInit != null) ? pathInit.pathToEnsemble() : null;
		c.getCompared().setPathInit(pathInit);
		Magnetization.limitY = 1;
		//
		ComparisonToEnsembles cte = new ComparisonToEnsembles(comparison, c);
		cte.start();
		//
		System.out.println("Comparing: "+c.getComparing().size()+" elements");
		System.out.println(c.getComparing().get_logs_elements());
		System.out.println("Compared: "+c.getCompared().size()+" elements");
		System.out.println(c.getCompared().get_logs_elements());
		//System.out.println(c.getComparing().get(c.getComparing().size()-2).getElement_pointed());
		if(pathInit != null) {
			System.out.println("PathInit: "+eInit.size()+" elements");
			System.out.println(eInit.get_logs_elements());
		}
		//print importances
		System.out.println("Importances: size: "+c.getEmotionalImpactPairs().size());
		for(int i=0; i<c.getComparing().size(); i++) {
			System.out.print("-"+c.getEmotionalImpactPairs().get(i));
		}
	}
	
	/*
	 * 
	 */
	
	public ComparisonToEnsembles(Comparison comparison, Consciousness consciousness) {
		this.comparison = comparison;
		this.consciousness = consciousness;
		this.comparing = consciousness.getComparing();
		this.compared = consciousness.getCompared();
	}
	
	//translate the comparison into a real ensemble with elements (equivalences and differences) for the comparing and compared
	public void start() {
		Logs.log("transforming comparison into elements...");
		/*
		 * we clear everything so we create a new consciousness from scratch
		 * we don't care because we still have the pathInit registered for later use
		 */
		consciousness.clear();
		//we also set ids to -1 mainly for a coherence purpose
		comparing.setId(-1);
		compared.setId(-1);
		/*
		 * we'll use the pathinit to add all the informations and calculate the importance of this new consciousness
		 * if it is null then we just make an empty ensemble
		 */
		eInit = (compared.getPathInit() == null) ? new Ensemble() : compared.getPathInit().pathToEnsemble();
		/*
		 * before merging we process the last pair of the comparison if this is a difference
		 * because in that case that means we have to process it differently than other differences
		 * because this is just before the future and we have to see if we cannot magnetize/diff it
		 * and keep a maximum of the future of pathinit at the same time
		 * so we continue to process the ensemble correctly even when it's not predicted but have a DIFFERENCE on the way
		 * 
		 * otherwise if we don't do that, any unpredicted DIFFERENCE will jsut make us change ensembles directly
		 * and not be solved through magnetization
		 * 
		 * so we always prioritize the future when we can
		 * see the different cases we dot that and why in Comparison
		 */
		optimizeFuture();
		/*
		 * we add back the information of the initial Path/Compared (pathInit) to not lose anything
		 * while transforming the diffs made at the comparison into elements
		 */
		merge();
		//we change the importance of the consciousness for the next prioritization algorithm to come
		consciousness.computeEmotionalImpact();
		/*
		 * we finish the merging by also changing in the text not only the list of elements 
		 * (it will be the prediction of the comparing that will change)
		 * normally the content of the compared doesn't change but since we cut the consciousness it can
		 */
		comparing.actualize_content();
		compared.actualize_content();
		//we test if everything is alright
		consciousness.notSameSizeEnsembleException();
		consciousness.notSameSizeImportancesException();
		//
		Logs.close_log();
	}

	private void optimizeFuture() {
		Logs.log("we optimize the future");
		//
		int i_last_pair = comparison.getDiffsNPos().getStrings_comparing().size()-1;
		Pair pairType = PairType.determinePair(comparison.getDiffsNPos().getStrings_comparing().get(i_last_pair), 
				comparison.getDiffsNPos().getStrings_compared().get(i_last_pair));
		Element eCompared = new Element(comparison.getDiffsNPos().getStrings_compared().get(i_last_pair), comparison.getDiffsNPos().getPositions_compared().get(i_last_pair));
		Element eComparing = new Element(comparison.getDiffsNPos().getStrings_comparing().get(i_last_pair), comparison.getDiffsNPos().getPositions_comparing().get(i_last_pair));
		/*
		 * if this is not a difference then we have nothing to test or process
		 * this is either an ADDITION so we have no future that means
		 * or an EQUIVALENCE with no DELETION before it so it's just a correct diff on all the timeline
		 */
		if(pairType == PairType.Pair.DIFFERENCE) {
			Logs.log("we're on a difference at the end of the comparison so we optimize it");
			//we search for the first element overlapping this pair in compared from pathinit
			for(int i=0; i<eInit.size(); i++) {
				//if the element overlaps in some way the current element of the new compared
				if(Overlapping.overlapping(eInit.get(i), eCompared)) {
					Logs.log("this einit element is overlapping: "+eInit.get(i).getContent()+", ecompared: "+eCompared.getContent()+", eComparing: "+eComparing.getContent());
					/*
					 * if the element begins at same place as element of comparing in the compared
					 * then it will automatically capitalize on it in the merge() algorithm
					 * if not it will just cut with diffinthree and do magnetization on both element of comparing and compared like for others
					 * 
					 * the key here is to add a DIFFERENCE at the right spot before adding a DELETION after the will act as the prediction
					 * 
					 * so overall we just put the last diff closer to the left when we can
					 * in order to give a chance tot the future as much as we can
					 */
					String new_diff_compared_string = eInit.get(i).getContent().substring(eCompared.getPosition()-eInit.get(i).getPosition());
					String new_deletion_compared_string = eCompared.getContent().substring(new_diff_compared_string.length());
					//we change the diff_n_pos accordingly by adding a DIFFERENCE and a DELETION that will be used for prediction as normal case
					comparison.getDiffsNPos().delete_pair(i_last_pair);
					comparison.getDiffsNPos().add_pair(i_last_pair, eComparing.getContent(), new_diff_compared_string, eComparing.getPosition(), eCompared.getPosition());
					//no need to add a DELETION if it's empty in compared too
					if(!new_deletion_compared_string.equals("")) {
						Logs.log("we also add a deletion at the end for the rest of the einit elements: "+new_deletion_compared_string);
						//
						comparison.getDiffsNPos().add_pair(i_last_pair+1, "", new_deletion_compared_string, eComparing.getPosition()+eComparing.getContent().length(), eCompared.getPosition()+new_diff_compared_string.length());
						//
						Logs.close_log();
					}
					//
					Logs.close_log();
					//no need to go further we only needed to process the first element overlapping
					break;
				}
				else if(i==eInit.size()-1) noOverlappingEInitFounException();
			}
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}

	private void merge() {
		Logs.log("Merging");
		//
		int i_eInit = 0;
		//we loop on the ..c & ..d
		for(int i=0; i<comparison.getDiffsNPos().getPositions_comparing().size(); i++) {
			/*
			 * we create new elements based on it
			 * and if it is the prediction we add same element to both comparing and compared
			 */
			//type of the pair we're in
			Pair pairType = PairType.determinePair(comparison.getDiffsNPos().getStrings_comparing().get(i), comparison.getDiffsNPos().getStrings_compared().get(i));
			//
			Element eComparing;
			Element eCompared = new Element(comparison.getDiffsNPos().getStrings_compared().get(i), comparison.getDiffsNPos().getPositions_compared().get(i));
			boolean after_present = after_present(i, pairType);
			if(!after_present) eComparing = new Element(comparison.getDiffsNPos().getStrings_comparing().get(i), comparison.getDiffsNPos().getPositions_comparing().get(i));
			else {
				eComparing = new Element(eCompared.getContent(), comparison.getDiffsNPos().getPositions_comparing().get(i));
				pairType = PairType.Pair.EQUIVALENCE;
			}
			//we add it to the consciousness, 
			comparing.add(eComparing);
			compared.add(eCompared);
			consciousness.getEmotionalImpactPairs().add(0.0);
			//we need another i indice because sometimes bcz of the diff we'll add more elements than there are in the diffnpos
			int i_pair = comparing.size()-1;
			//boolean to say if we lose an element from the pathinit by creating a new pair of elements
			boolean removeImportanceEInit = false;
			//
			Logs.log("eComparing: "+eComparing.getContent()+", eCompared: "+eCompared.getContent()+", pairType: "+pairType);
			//if we're not on an addition first (because in this case nothing has to be merged obviously and also we can't compute the overlaps)
			if(pairType != Pair.ADDITION) {
				/*
				 * we loop on the pathinit (compared) to see which element is positioned on this pair (using the new compared)
				 * we increment i_eInit everytime the element is counted already or processed
				 * we need to do this to avoid duplicates in overlapping and therefore in calculating the computedImportance
				 * 	note that we increment only when overlapping because sometimes it will never overlap,
				 * 	when the previous one was overlapping multiple elements of the compared at the same time
				 */
				for(int j=i_eInit; j<eInit.size(); j++) {
					//if the element overlaps in some way the current element of the new compared
					if(Overlapping.overlapping(eInit.get(j), eCompared)) {
						//
						Logs.log("Overlaped found eInit: "+eInit.get(j).getContent()+", i_eInit: "+i_eInit);
						/*
						 * if we are on an equivalence
						 * we can inherit multiple equivalent elements from the pathinit
						 * as we can diff them also in the comparing
						 * 
						 * but below as you'll see we don't do that is it is not an equivalence
						 * because we cannot diff the comparing in return
						 * because we cannot have multiple additions or deletions or differences consecutiveley, this is impossible
						 * 	this wouldn't make any sense
						 */
						if(pairType == Pair.EQUIVALENCE) {
							//boolean to know if we found a correspondance in einit or not for the importance after
							boolean correspondanceFound = false;
							//variable to know if we looped multiple times or not on diffinthree
							int j_tmp = j;
							//if the element corresponds even partially inside
							while(j<eInit.size() 
									&& Overlapping.partiallyEqualInside(eInit.get(j), eCompared)) {
								//we increment e_init if we loop multiple times bcz of the diffs
								if(j > j_tmp) i_eInit++;
								//if this is not the first loop we remove the importance we just added before as we'll remove the corresponding element during the diffinthree
								correspondanceFound = true;
								/*
								 * not that here in the diffInThree function we never add the right part of the diff into the computedImportance
								 * as we do it after
								 * and also to avoid duplicates inside the loop of the function
								 */
								DiffResult dr = diffInThree(eInit.get(j), eComparing, eCompared, i_pair, after_present, i);
								i_pair = dr.getI_pair();
								eComparing = dr.geteComparing();
								eCompared = dr.geteCompared();
								j++;
							}
							//else we just consider it as a loss
							//this case happens when the overlap is over the end of the element
							if(!correspondanceFound) {
								//
								Logs.log("No correspondance found");
								Logs.close_log();
								/*
								 * note that we indicate if this is a virtual element or not even in the case of einit 
								 * because sometimes the compared can be the current comparing because of magnetization on the present possibility
								 */
								removeImportanceEInit = true;
							}
						}
						//else if we are on a classic difference
						else if(pairType == Pair.DIFFERENCE || pairType == Pair.DELETION) {
							/*
							 * we check first if einit fully corresponds to eCompared
							 * in that case we must make the ecompared inherit the einit
							 * 	both for avoid duplicate when we register()
							 * 	and also for reflexion when we have to update emotionalImpact of this pair if shifting
							 */
							if(Overlapping.equal(eInit.get(j), eCompared)) {
								Logs.log("it's a "+pairType+", and it's perfectly corresponding");
								//
								compared.remove(i_pair);
								eCompared = CopyObjects.copyObject(eInit.get(j));
								compared.add(i_pair, eCompared);
								//we set the comparing to the same family
								if(pairType == Pair.DIFFERENCE) comparing.get(i_pair).setList(eInit.get(j).getList());
								//
								Logs.close_log();
							}
							/*
							 * and then if it cannot inherit we just count it as a loss
							 * else it will be processed below as a normal difference, but with the importance of einit inherited
							 * 
							 * note that we indicate if this is a virtual element or not even in the case of einit 
							 * because sometimes the compared can be the current comparing because of magnetization on the present possibility
							 */
							else {
								removeImportanceEInit = true;
							}
						}
						/*
						 * note that it is impossible to have an addition here as we exclude it before the loop
						 */
						//we increment e_init
						i_eInit++;
						//
						Logs.close_log();
					}
				}
			}
			/*
			 * we compute the importance of the initial pair also
			 * we don't have anything to touch in the consciousness
			 */
			Logs.log("we add importance of initial pair: "+pairType+", removeimportance einit? "+removeImportanceEInit+", after_present: "+after_present);
			/*
			 * we check through magnetization if we can solve the problem
			 * it won't run if the current pair is an equivalence anw
			 */
			PairType.Pair pairTypeMagnetization = (magnetizePair(i_pair, pairType, i)) ? PairType.Pair.EQUIVALENCE : pairType;
			//
			double importance_pair_add = ComputeImportance.computeImportance(eComparing, eCompared, pairTypeMagnetization, after_present, true);
			double importance_einit_remove = ((removeImportanceEInit) ? ComputeImportance.calculateImportance(eInit.get(i_eInit-1), after_present, true) : 0.0);
			//
			Logs.log("pairTypeMagnetization: "+pairTypeMagnetization+", importance_pair_add: "+importance_pair_add+", importance_einit_remove: "+importance_einit_remove);
			//
			consciousness.getEmotionalImpactPairs().set(i_pair, 
					consciousness.getEmotionalImpactPairs().get(i_pair) 
					+ importance_pair_add
					- importance_einit_remove);
			//
			Logs.close_log();
			Logs.close_log();
			Logs.close_log();
		}
		//
		Logs.close_log();
	}

	/*
	 * here we don't increment i_pair on the middle element because we have to loop on the last added pair next loop
	 */
	private DiffResult diffInThree(Element eInit, Element eComparing, Element eCompared, int i_pair, boolean after_present, int i) {
		//then we diff it and add it in three parts both inside compared and comparing
		Logs.log("We found some diffs: eInit: "+eInit.getContent()+", eCompared: "+eCompared.getContent());
		//if so we differentiate this element in three in both comparing and compared and add the initial one on the middle between the two new ones (if not empty)
		Element eMiddleCompared = CopyObjects.copyObject(eInit);
		Element eLeftCompared = new Element(eCompared.getContent().substring(0, eMiddleCompared.getPosition()-eCompared.getPosition()), eCompared.getPosition());
		Element eRightCompared = new Element(eCompared.getContent().substring((eMiddleCompared.getPosition()-eCompared.getPosition())+eMiddleCompared.getContent().length(), eCompared.getContent().length()), eMiddleCompared.getPosition()+eMiddleCompared.getContent().length());
		//
		Element eLeftComparing = new Element(eLeftCompared.getContent(), eComparing.getPosition());
		Element eMiddleComparing = new Element(eMiddleCompared.getContent(), eComparing.getPosition()+eLeftComparing.getContent().length());
		Element eRightComparing = new Element(eRightCompared.getContent(), eComparing.getPosition()+eLeftComparing.getContent().length()+eMiddleComparing.getContent().length());
		/*
		 * we inherit useful properties from compared to comparing (those who serve reflexion basically)
		 */
		eMiddleComparing.setList(eMiddleCompared.getList());
		eMiddleComparing.setElement_pointed(eMiddleCompared.getElement_pointed());
		eMiddleComparing.setList_pointed(eMiddleCompared.getList_pointed());
		//
		Logs.log("We remove: comparing: "+comparing.get(i_pair).getContent()+", compared: "+compared.get(i_pair).getContent());
		Logs.close_log();
		//we remove of course the current pair of element in place
		comparing.remove(i_pair);
		compared.remove(i_pair);
		consciousness.getEmotionalImpactPairs().remove(i_pair);
		//
		if(!eLeftCompared.getContent().equals("")) {
			Logs.log("We add on left: comparing: "+eLeftComparing.getContent()+", compared: "+eLeftCompared.getContent());
			Logs.close_log();
			//we add the element
			comparing.add(i_pair, eLeftComparing);
			compared.add(i_pair, eLeftCompared);
			/*
			 * here the pair can be a difference or an equivalence
			 * so if it is a difference we try to magnetize it
			 * 	and then if it was magnetized on the same list
			 * 	we consider it as an EQUIVALENCE for computing the importance of the pair
			 * 	because that means the problem has been solved
			 */
			PairType.Pair pairTypeMagnetization = PairType.determinePair(eLeftComparing, eLeftCompared);
			if(pairTypeMagnetization == PairType.Pair.DIFFERENCE) {
				pairTypeMagnetization = (magnetizePair(i_pair, pairTypeMagnetization, i)) ? PairType.Pair.EQUIVALENCE : PairType.Pair.DIFFERENCE;
			}
			//
			double importance_pair_add = ComputeImportance.computeImportance(eLeftComparing, eLeftCompared, pairTypeMagnetization, after_present, true);
			//
			Logs.log("pairTypeMagnetization: "+pairTypeMagnetization+", importance_pair_add: "+importance_pair_add);
			Logs.close_log();
			//
			consciousness.getEmotionalImpactPairs().add(i_pair, 0.0);
			consciousness.getEmotionalImpactPairs().set(i_pair, 
					consciousness.getEmotionalImpactPairs().get(i_pair) 
					+ importance_pair_add);
			//
			i_pair++;
		}
		//
		Logs.log("We add the element: comparing: "+eMiddleComparing.getContent()+", compared: "+eMiddleCompared.getContent());
		Logs.close_log();
		//we add the element
		comparing.add(i_pair, eMiddleComparing);
		compared.add(i_pair, eMiddleCompared);
		//
		eComparing = eMiddleComparing;
		eCompared = eMiddleCompared;
		//
		consciousness.getEmotionalImpactPairs().add(i_pair, 0.0);
		//we don't add the one on the right if it is empty because the left one is already fully equal
		if(!eRightCompared.getContent().equals("")) {
			/*
			 * we add importance of middle element only if something after
			 * otherwise it will be done a duplicated time in the main loop
			 * 
			 * note that here we don't even need to magnetize since equivalences are not magnetized
			 */
			//
			double importance_pair_add = ComputeImportance.computeImportance(eMiddleComparing, eMiddleCompared, Pair.EQUIVALENCE, after_present, true);
			//
			consciousness.getEmotionalImpactPairs().set(i_pair, 
					consciousness.getEmotionalImpactPairs().get(i_pair) 
					+ importance_pair_add);
			//
			Logs.log("We add on right: comparing: "+eRightComparing.getContent()+", compared: "+eRightCompared.getContent());
			Logs.log("importance_pair_add: "+importance_pair_add);
			//
			Logs.close_log();
			Logs.close_log();
			//
			comparing.add(i_pair+1, eRightComparing);
			compared.add(i_pair+1, eRightCompared);
			//
			eComparing = eRightComparing;
			eCompared = eRightCompared;
			//
			consciousness.getEmotionalImpactPairs().add(i_pair+1, 0.0);
			/*
			 * here we don't add importance because
			 * either it will be removed at next loop if coresspondancefound anyway and reapplied after
			 * or it is last loop of correspondance (diff) and it will be added at the end of main loop anyway
			 * 	so if we added here it would be a duplicate
			 */
			i_pair++;
		}
		//
		DiffResult dr = new DiffResult(i_pair, eComparing, eCompared);
		//
		Logs.close_log();
		//
		return dr;
	}

	/*
	 * not that here setOriginToMax has normally already been called before in the constructor of Consciousness/Subconsciousness
	 * and that nothing else has been registered since then
	 * 
	 * this method returns true if magnetized on same list or else false
	 */
	public boolean magnetizePair(int i_pair, PairType.Pair pairType, int i) {
		Logs.log("Magnetizing normal element");
		//
		boolean same_list_pointed = false;
		/*
		 * if this is a difference 
		 * (if empty difference then we will only magnetize the non empty element of the pair
		 * 	but no need for equivalences, because the theory says that magnetization of elements
		 * 	only happens in order to fulfill a lack, which is not present in equivalences by definition)
		 * 
		 * note also that here anything after the present won't fulfill this condition
		 * since we reinit everything at each loop 
		 * and that therefore the prediction is forcibly only equivalent pairs of elements (cuz no reflexion on it yet)
		 */
		if(pairType != PairType.Pair.EQUIVALENCE) {
			Logs.log("we're on the pair i: "+i_pair+", eca: "+comparing.get(i_pair).getContent()+", ece: "+compared.get(i_pair).getContent());
			/*
			 * then we magnetize the two element of the pair using the same magnetization algorithm as before
			 * not that here it is not possible that the element has bond 
			 * bcz since it is a difference it cannot have inherited anything from the compared
			 * 
			 * also note that if compared element is already magnetized then we don't redo it (cf in the magentize() function)
			 * and also if we're on a grv, we don't do anything either				 
			 * 
			 * here for the comparing, if this is the last element of the present and that we are on a DIFFERENCE 
			 * 	(or ADDITION works too)
			 * 	and for SUPPRESSIONS it is impossible anw)
			 * 	since we transformed it to a DIFFERENCE ALREADY before in Comparison at this stage)
			 * then the magnetization query won't be strict but allow a different future
			 * 	and then if this is the case we'll have to change txt of element in comparing and in diff_n_pos and the position of next diff_n_pos 
			 * 		(which is a DELETION btw but we still need its position)
			 */
			if(//
					//if this is the DIFFERENCE before the final DELETION (cannot be an EQUIVALENCE here bcz of previous condition)
					(i == comparison.getDiffsNPos().getPositions_comparing().size()-2 && 
					comparison.getDiffsNPos().getStrings_comparing().get(i+1).equals("")) 
					||
					//or if this is just a final DIFFERENCE OR ADDITION
					(i == comparison.getDiffsNPos().getPositions_comparing().size()-1 && 
					(pairType == PairType.Pair.DIFFERENCE || pairType == PairType.Pair.ADDITION))) {
				//
				Logs.log("Difference before final deletion: "+(i == comparison.getDiffsNPos().getPositions_comparing().size()-2 && 
						comparison.getDiffsNPos().getStrings_comparing().get(i+1).equals(""))+
						", Final Difference or Addition: "+(i == comparison.getDiffsNPos().getPositions_comparing().size()-1 && 
						(pairType == PairType.Pair.DIFFERENCE || pairType == PairType.Pair.ADDITION))+
						", pairtype: "+pairType);
				//we try to magnetize it without being strict on the future
				String previous_txt_element = comparing.get(i_pair).getContent();
				comparing.get(i_pair).magnetize(false);
				//if the text changed that means we changed the future so we have to update corresponding variables like said above
				if(!previous_txt_element.equals(comparing.get(i_pair).getContent())) {
					Logs.log("the magnetized element has been prolonged in the future from: "+previous_txt_element+", to: "+comparing.get(i_pair).getContent());
					//
					comparison.getDiffsNPos().getStrings_comparing().set(i, comparing.get(i_pair).getContent());
					//we update position of next DELETION if existing
					if(i == comparison.getDiffsNPos().getPositions_comparing().size()-2) {
						//
						comparison.getDiffsNPos().getPositions_comparing().set(i+1,	
							comparison.getDiffsNPos().getPositions_comparing().get(i+1)+
							(comparing.get(i_pair).getContent().length()-previous_txt_element.length()));
					}
					//no need to change cursor present btw it stays the same
					//
					Logs.close_log();
				}
				//
				Logs.close_log();
			}
			else comparing.get(i_pair).magnetize(true);
			//we magnetize the compared element if not already done (decided inside the function)
			compared.get(i_pair).magnetize(true);
			//we check if we found them on the same list
			if(comparing.get(i_pair).getList_pointed() != -1 && 
					comparing.get(i_pair).getList_pointed() == compared.get(i_pair).getList_pointed()) {
				//
				same_list_pointed = true;
			}
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
		//
		return same_list_pointed;
	}

	private boolean after_present(int i, PairType.Pair pairType) {
		/*
		 * Remember that we already moved forward before the comparison in Main.
		 * Also if we are after the present in the comparing 
		 * (even if this is only an empty element - and this is what it should be at this point)
		 * then that also means we are after the present in the compared btw
		 */
		Logs.log("after_present: i: "+i+", pairtype: "+pairType+", size_diffs: "+comparison.getDiffsNPos().getPositions_comparing().size()+", string: "+comparison.getDiffsNPos().getStrings_comparing().get(i));
		Logs.close_log();
		return (i == comparison.getDiffsNPos().getPositions_comparing().size()-1 &&
				pairType == PairType.Pair.DELETION);
	}
	
	/*
	 * 
	 */
	
	private void noOverlappingEInitFounException() {
		try {
			throw new NoOverlappingEInitFounException();
		}
		catch (NoOverlappingEInitFounException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */
	
	private class DiffResult {
	    private int i_pair;
	    private Element eComparing;
	    private Element eCompared;

	    public DiffResult(int i_pair, Element eComparing, Element eCompared) {
	        this.i_pair = i_pair;
	        this.eComparing = eComparing;
	        this.eCompared = eCompared;
	    }

	    public int getI_pair() {
	        return i_pair;
	    }

	    public Element geteComparing() {
	        return eComparing;
	    }

	    public Element geteCompared() {
	        return eCompared;
	    }
	}

}
