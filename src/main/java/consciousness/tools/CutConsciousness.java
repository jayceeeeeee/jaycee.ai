package consciousness.tools;

import consciousness.Compared;
import consciousness.Comparing;
import consciousness.Consciousness;
import consciousness.Subconsciousness;
import consciousness.tools.EnsembleComparison.ExtendedOn;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import exceptions.EmptyEnsembleException;
import exceptions.TwoEmptyElementsOnSamePairException;
import logs.Logs;
import main.Main;
import tools.CopyObjects;

public class CutConsciousness {

	private Consciousness consciousness = null;
	/*
	 * we set up some variables to make it easier in the code
	 */
	private Comparing comparing;
	private Compared compared;
	private Path pathInitCompared;
	
	public CutConsciousness(Consciousness consciousness) {
		this.consciousness = consciousness;
		this.comparing = consciousness.getComparing();
		this.compared = consciousness.getCompared();
		this.pathInitCompared = compared.getPathInit();
	}
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		
	}
	
	/*
	 * 
	 */
	
	public void start() {
		Logs.log("Cutting "+consciousness.getClass());
		/*
		 * not that if el is null, and em only contains an empty element
		 * that means that pathInit was null
		 * but this will be the job of the registration algorithm to know what to do with that, not here
		 * 
		 * after that we normally have removed the el already so we have nothing more to do
		 * em will just be the compared itself
		 */
		if(pathInitCompared != null) determineElCompared();
		emptyEnsembleException(compared);
		/*
		 * note that we don't need to do anything for the comparing
		 * since el and em don't move in terms of position
		 * so nothing to determine
		 */
		//we update the content of the comparing and compared
		comparing.actualize_content();
		compared.actualize_content();
		//we recompute the importance
		consciousness.computeEmotionalImpact();
		//we test if everything is alright
		consciousness.notSameSizeEnsembleException();
		consciousness.notSameSizeImportancesException();
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */

	private void determineElCompared() {
		Logs.log("We determine el_compared, comparing: "+comparing.getContent()+
				", comparing_id: "+comparing.getId()+
				", compared: "+compared.getContent()+
				", compared_id: "+compared.getId()+
				", pathinit_compared: "+pathInitCompared.getTxt()+
				", pathinit_compared_id: "+pathInitCompared.getId()+
				(
					(pathInitCompared.getEl() != null) ?
					(", pathinit_compared_el: "+pathInitCompared.getEl().getContent()+
					", pathinit_compared_el_id: "+pathInitCompared.getEl().getId())	
					:
					"pathinit_compared_el: null"
				)
				+
				", pathinit_compared_em: "+pathInitCompared.getEm().getContent()+
				", pathinit_compared_em_id: "+pathInitCompared.getEm().getId());
		//
		/*
		 * note that here if the pathInit is null due to no magnetization 
		 * then an empty element has been added in the compared in the ComparisonToEnsemble algorithm already
		 * so compared.get(0) exists but is empty
		 * and logically in that case e0Comparing cannot be empty
		 */
		//we test there is is no problem
		pairOfEmptyElementsException(comparing.get(0), compared.get(0));
		//if comparing begins by an empty element then that means that we can cut the compared on the left
		if(comparing.get(0).getContent().equals("")) {
			Logs.log("The comparing begins by an empty element so we have an el, e0Compared: "+compared.get(0).getContent());
			//
			compared.setEl(new Ensemble());
			int beginningEm = compared.get(0).getContent().length();
			//if we are exactly on the em then we ca just copy
			if(pathInitCompared.getElTxt().length() == beginningEm) {
				extendOnEmCompared();
			}
			//else we have to diff
			else {
				determineExtensionTypeSubconsciousness(beginningEm);
				//we diff
				diffElCompared(beginningEm);
			}
			//we actualize everything needed
			actualizeConsciousnessAfterCut();
			/*
			 * set elel
			 */
			setElelCompared(beginningEm);
			/*
			 * el cannot be empty
			 */
			emptyEnsembleException(compared.getEl());
			//
			Logs.close_log();
		}
		/*
		 * else that means em has been fully extended on elinit so el will become the el of elinit
		 * 
		 * note that in the case of a magnetization on present, we cannot ever fully extend on the el of pathinit
		 * simply because the comparing would be trying to extend over itself, which is impossible
		 * since the comparing can extend only in itself
		 * meaning that if we're here and that we magnetized on the present, 
		 * 	that would only mean that it's the first ensemble in the db so elinit would be null anyway
		 */
		else {
			extendOnElCompared();
		}
		//
		Logs.log(
		(
				(compared.getEl() != null) ? 
				("el: "+compared.getEl().getContent()+
				", el_id: "+compared.getEl().getId())
				:
				"el: null"
			)+
			(
				(compared.getElel() != null) ? 
				(", el_el: "+compared.getElel().getContent()+
				", el_el_id: "+compared.getElel().getId())
				:
				", elel: null"
			)
		);
		Logs.close_log();
		Logs.close_log();
	}
	
	/*
	 * 
	 */
	
	private void extendOnEmCompared() {
		Logs.log("we extended ON_EM (e0compared == pathinit.el) so we copy el of pathinit_compared");
		//
		if(consciousness.getClass() == Subconsciousness.class) {
			Main.consciousness.getSubconsciousness().getCompared().setExtendedOn(ExtendedOn.ON_EM);
		}
		//
		compared.setEl(CopyObjects.copyArrayListEnsemble(pathInitCompared.getEl()));
		//
		Logs.close_log();
	}

	private void extendOnElCompared() {
		Logs.log("We don't have any el to create because em has been fully extended ON_EL so el = pathinit.el.findEl OR "
				+ "Main.comparing.elel if pathinit.el.id == -1, and elel = pathinit.el.findEl.findEl, "+
				((pathInitCompared.getEl() != null) ? "pathinit.el.id: "+pathInitCompared.getEl().getId() : "pathinit.el: null"));
		//we set el to el of elinit and elel to el of el of elinit if existing
		compared.setEl(
						(pathInitCompared.getEl() != null) ? 
						(
							(pathInitCompared.getEl().getId() == -1) ? 
							Main.consciousness.getComparing().getElel() 
							: 
							pathInitCompared.getEl().findEl()
						) 
						: 
						null
					);
		compared.setElel(compared.getEl() != null ? compared.getEl().findEl() : null);
		/*
		 * if this is the subconsciousness then we set the extendedOn variable for the compared 
		 * as we'll need it if we register Main.consciousness
		 */
		if(consciousness.getClass() == Subconsciousness.class) {
			Main.consciousness.getSubconsciousness().getCompared().setExtendedOn(ExtendedOn.ON_EL);
		}
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */

	private void determineExtensionTypeSubconsciousness(int beginningEm) {
		if(consciousness.getClass() == Subconsciousness.class) {
			//if beginningel is 0 AND there was an el (because if there wasn't it will be equal to 0 as well)
			if(beginningEm < pathInitCompared.getElTxt().length()) {
				Main.consciousness.getSubconsciousness().getCompared().setExtendedOn(ExtendedOn.BEFORE_EM);
			}
			//here beginningEl can equal to 0 if el wasn't exsiting that's why we test this condition instead
			else if(beginningEm > pathInitCompared.getElTxt().length()) {
				Main.consciousness.getSubconsciousness().getCompared().setExtendedOn(ExtendedOn.AFTER_EM);
			}
		}
	}

	private void diffElCompared(int beginningEm) {
		Logs.log("we diff the el_compared, ensembleToMergeWith: "+
				(
					(beginningEm > pathInitCompared.getElTxt().length()) ? 
					"pathinit_compared_em: "+pathInitCompared.getEm().getContent()
					:
					"pathinit_compared_el: "+pathInitCompared.getEl().getContent()
				));
		/*
		 * note that here we assume that beginningem cannot be equal to pathinit_el.length because of previous conditions
		 * this works even if pathinit.el == null, as in this case pathinit.el.txt == ""
		 */
		Ensemble ensembleToMergeWith = (beginningEm > pathInitCompared.getElTxt().length()) ? pathInitCompared.getEm() : pathInitCompared.getEl();
		int length_el_before = (beginningEm > pathInitCompared.getElTxt().length()) ? ((pathInitCompared.getEl() != null) ? pathInitCompared.getEl().getContent().length() : 0) : 0;
		//we loop on all the elements
		for(int i=0; i<ensembleToMergeWith.size(); i++) {
			Logs.log("Element: "+ensembleToMergeWith.get(i).getContent()+", position: "+ensembleToMergeWith.get(i).getPosition()+", beginningEm: "+beginningEm);
			//as long as the element ends before the beginning of em we add it to el
			if(length_el_before+ensembleToMergeWith.get(i).getPosition()+ensembleToMergeWith.get(i).getContent().length() <= beginningEm) {
				Logs.log("We add it");
				Logs.close_log();
				//
				compared.getEl().add(ensembleToMergeWith.get(i));
			}
			//else if we end after and overlapping, then we create a new element by differentiating it (beginningEm = e0.position+e0.length bcz e0 begins at 0)
			else if(length_el_before+ensembleToMergeWith.get(i).getPosition() < beginningEm &&
					length_el_before+ensembleToMergeWith.get(i).getPosition()+ensembleToMergeWith.get(i).getContent().length() > beginningEm) {
				Logs.log("It's overlapping so we add a differentiation of it");
				Logs.close_log();
				//
				int overlap = length_el_before+ensembleToMergeWith.get(i).getPosition()+ensembleToMergeWith.get(i).getContent().length() - beginningEm;
				Element eDiff = new Element(ensembleToMergeWith.get(i).getContent().substring(0, ensembleToMergeWith.get(i).getContent().length()-overlap), ensembleToMergeWith.get(i).getPosition());
				compared.getEl().add(eDiff);
			}
			//else that means that we are after em already so nothing to add anymore so we end it
			else {
				Logs.log("We finished");
				Logs.close_log();
				Logs.close_log();
				//
				break;
			}
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */

	private void actualizeConsciousnessAfterCut() {
		//we remove the empty element from the comparing and the corresponding generalized element from the current compared
		comparing.remove(0);
		compared.remove(0);
		//we actualize position of compared bcz we remove what we cut and no need for comparing because the first element was empty
		compared.actualize_positions();
		//we remove the corresponding importance
		consciousness.getEmotionalImpactPairs().remove(0);
		//we update the content of el and also its positions because sometimes el will begin at beginning of eminit and not elinit
		compared.getEl().actualize_positions();
		compared.getEl().actualize_content();
	}

	private void setElelCompared(int beginningEm) {
		Logs.log("we set elel");
		/*
		 * we set elel
		 * 
		 * if el begins at eminit and not elinit then the elel becomes elinit (if existing of course)
		 * note also that elinit can = -1 in the case of two consecutive present magnetization
		 * 	so we would have el = -1 and elel = -1 after that code
		 * 	but since that would mean we are in the subconsiousness here then the elel will be updated after registration if prioritization happens
		 * 	so no problem
		 */
		if(beginningEm > pathInitCompared.getElTxt().length()) {
			Logs.log("el is AFTER_EM of pathinit so elel == pathinit.el");
			//
			compared.setElel(pathInitCompared.getEl());
			//
			Logs.close_log();
		}
		/*
		 * else if existing and begins on the elinit, elel becomes el of elinit
		 * here if elinit = -1 then el too but for elel we'll take Main.comparing.elel 
		 * bcz that means it was a magnetization on present so elel is same for main.comparing and this new compared
		 * (no need to do a copy bcz el and elel never change in the process between two terminate/registration anw)
		 */
		else if(pathInitCompared.getEl() != null) {
			Logs.log("el is either pathinit.el (bcz compared extended ON_EM) or BEFORE_EL so elel == pathinit.el.findEl OR Main.comparing.elel if pathinit.el.id == -1, pathinit.el.id: "+pathInitCompared.getEl().getId());
			//
			compared.setElel((pathInitCompared.getEl().getId() == -1) ? 
					Main.consciousness.getComparing().getElel() : 
					pathInitCompared.getEl().findEl());
			//
			Logs.close_log();
		}
		//else that means it doesn't exist bcz it's the first ensemble, so elel is null
		else {
			Logs.log("elel set to null bcz first ensemble in db");
			//
			compared.setElel(null);
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */

	private void emptyEnsembleException(Ensemble c) {
		try {
			if(c.size() == 0) throw new EmptyEnsembleException();
		}
		catch(EmptyEnsembleException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}

	/*
	 * 
	 */

	private void pairOfEmptyElementsException(Element e1, Element e2) {
		try {
			if(e1.getContent().equals("") && e2.getContent().equals("")) throw new TwoEmptyElementsOnSamePairException();
		}
		catch (TwoEmptyElementsOnSamePairException e){
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	public Consciousness getConsciousness() {
		return consciousness;
	}

	public void setConsciousness(Consciousness consciousness) {
		this.consciousness = consciousness;
	}
	
}
