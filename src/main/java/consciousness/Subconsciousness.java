package consciousness;

import consciousness.tools.EnsembleComparison.ExtendedOn;
import db.structure.Element;
import db.structure.Ensemble;
import db.structure.Path;
import exceptions.ExtensionTooLongException;
import exceptions.NoMatchInPathException;
import logs.Logs;
import magnetization.Magnetization;
import main.Main;
import tools.CopyObjects;

public class Subconsciousness extends Consciousness {
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		
	}
	
	/*
	 * 
	 */

	public Subconsciousness() {
		
	}

	public Subconsciousness(String character) {
		/*
		 * magnetization here
		 * we can reuse the super constructor which does the same thing already
		 */
		init(character, Magnetization.Type.SUBCONSCIOUS);
	}

	/*
	 * also here before comparison we have to set a new Comparing (new content)
	 * so we do the comparison on the extension that just happened and not more or less
	 * and we'll do this in this function
	 * 
	 * note also that we have to set the present cursor just before the new carac as the moce forward function is called just after
	 * 
	 * note also that we prioritize the maximal extension over the position to wich it matches inside the path
	 */
	protected void initComparisonStart() {
		Logs.log("Init comparison start by reprocessing extension");
		//if we magnetized on something
		if(compared.getPathInit() != null) {
			Logs.log("compared_pathinit: "+compared.getPathInit().getTxt()+
					", compared_pathinit_id: "+compared.getPathInit().getId()+
					(
						(compared.getPathInit().getEl() != null) ? 
						(", el: "+compared.getPathInit().getElTxt()+
						", el_id: "+compared.getPathInit().getElId())
						:
						", el: null"
					)+
					", em: "+compared.getPathInit().getEmTxt()+
					", em_id: "+compared.getPathInit().getEmId());
			/*
			 * (it won't ever be equal to -1 since we magnetize on em so it will always match)
			 * best_match = the match with the most extended txt
			 */
			int best_match = compared.getPathInit().getEmTxt().indexOf(comparing.getContent());
			if(best_match == -1) noMatchInPathException();
			//we add the length of the el
			best_match += compared.getPathInit().getElTxt().length();
			/*
			 * we re process the extension like in the magnetization query to know where it ends and if it's before first match
			 * here the last element before cursor cannot overlap on it as we just add_unprediction
			 */
			int indicebeforeFuture = Main.consciousness.getComparing().getILastElementBeforeCursor();
			//we create a path to concatenate main_comparing and its el easily
			Path path_tmp = new Path(Main.consciousness.getComparing().getEl(), Main.consciousness.getComparing());
			Ensemble ensemble_path_comparing = path_tmp.pathToEnsemble();
			if(path_tmp.getEl() != null) indicebeforeFuture += path_tmp.getEl().size();
			//
			Logs.log("path_main_comparing: "+ensemble_path_comparing.getContent()+
						", main_comparing: "+ Main.consciousness.getComparing().getContent()+
						", main_comparing_id: "+Main.consciousness.getComparing().getId()+
						(
							(Main.consciousness.getComparing().getEl() != null) ?
								(", main_comparing_el: "+Main.consciousness.getComparing().getEl().getContent()+
								", main_comparing_el_id: "+Main.consciousness.getComparing().getId())
								: 
								(", main_comparing_el: null")
						)
					);
			Logs.close_log();
			//
			String extension = comparing.getContent();
			String txt_comparing = extension;
			boolean matched_extension = true;
			//
			int i=indicebeforeFuture;
			while(i>=0 && matched_extension) {
				//
				Logs.log("current extension: "+extension);
				Logs.log("the element we add as extension: "+ensemble_path_comparing.get(i).getContent());
				//
				String content_element = ensemble_path_comparing.get(i).getContent();
				int end_position_element = ensemble_path_comparing.get(i).getPosition()-((Main.consciousness.getComparing().getEl() != null) ? Main.consciousness.getComparing().getEl().getContent().length() : 0)+ensemble_path_comparing.get(i).getContent().length();
				if(end_position_element > Main.consciousness.getComparing().getPresentCursor()+1) {
					content_element = ensemble_path_comparing.get(i).getContent().substring(0, ensemble_path_comparing.get(i).getContent().length()-(end_position_element-(Main.consciousness.getComparing().getPresentCursor()+1)));
					//
					Logs.log("the element is overlapping the present so we cut it: "+content_element);
					Logs.close_log();
				}
				extension = content_element + extension;
				/*
				 * we use the indexof function to make sure the extension is present at least one character inside em 
				 * and not fully into eg which is not what we want
				 * 
				 * we also check that the new pos is before the old one otherwise it is not really an extension
				 * it can happen when there are multiple match of the first carac in the em_txt
				 */
				int pos_match = compared.getPathInit().getTxt().indexOf(extension, compared.getPathInit().getElTxt().length()+1-extension.length());
				matched_extension = (pos_match != -1);
				if(matched_extension) {
					best_match = pos_match;
					txt_comparing = extension;
				}
				i--;
				//
				Logs.close_log();
				Logs.close_log();
			}
			Logs.log("best_match: "+best_match+", extension max ca: "+txt_comparing);
			Logs.close_log();
			//
			compared.setStartComparison(best_match);
			comparing.setContent(txt_comparing);
			comparing.setPresentCursor(txt_comparing.length()-2);
			//
			Logs.close_log();
		}
		/*
		 * else we let compared.startcomparison to 0 (default)
		 * and content and cursor of comparing to where they are too
		 */
		Logs.close_log();
	}
	
	protected void initElComparing() {
		Logs.log("init el comparing");
		//
		String comparing_present_content = Main.consciousness.getComparing().getPresentContent();
		String path_present_content = 
				((Main.consciousness.getComparing().getEl() == null) ? "" : Main.consciousness.getComparing().getEl().getContent())
				+ comparing_present_content;
		//we substring the new unpredicted carac that has not been yet accounted in the present comparing above
		String new_present_content = comparing.getContent().substring(0, comparing.getContent().length()-1);
		//we test there is no problem
		extensionTooLongException(path_present_content, new_present_content);
		//
		Logs.log("main_comparing_el+main_comparing content: "+path_present_content+
				", main_comparing_content: "+comparing_present_content+
				", new present content: "+new_present_content);
		Logs.close_log();
		//if we begin this new comparing after the beginning of the current one
		if(new_present_content.length() < path_present_content.length()) {
			Logs.log("we didn't extended the new comparing to the end of the main_comparing_el");
			//if we are right on the el (beginning of comparing)
			if(new_present_content.length() == comparing_present_content.length()) {
				Logs.log("we extended right on the end of the main_comparing");
				/*
				 * then we just have to copy el and elel to the el and elel of the new comparing
				 * and no need to create anything
				 * 
				 * note that in that case elel could never be equal to -1 since it would already have been registered in the main comparing
				 * but el can be if it was a magnetization on present for this main comparing
				 * in that case, if we register it after prioritization, we'll also update the el of this subconsciousness
				 */
				comparing.setExtendedOn(ExtendedOn.ON_EM);
				//
				this.comparing.setEl(Main.consciousness.getComparing().getEl());
				this.comparing.setElel(Main.consciousness.getComparing().getElel());
				//
				Logs.log(
							(
								(comparing.getEl() != null) ? 
								("new_el: "+comparing.getEl().getContent()+
								", new_el_id: "+comparing.getEl().getId())
								:
								", new_el: null"
							)+
							(
								(comparing.getElel() != null) ? 
								(", new_el_el: "+comparing.getElel().getContent()+
								", new_el_el_id: "+comparing.getElel().getId())
								:
								", new_elel: null"
							)
						);
				Logs.close_log();
				Logs.close_log();
			}
			else {
				Logs.log("we have to diff the el");
				/*
				 * then we create a new ensemble in between
				 * and set el to this new ensemble and elel to the el of the current comparing
				 * 
				 * note that in that case it becomes possible that both el and elel == -1 because of magnetization on present
				 * however elel will be instantaneously changed by the prioritization algorithm once registering if we prioritize
				 * and if we don't even prioritize then we don't care because this new comparing will simply be ignored anyway
				 * 
				 * also note that the new differentiated ensemble we're creating based on the comparing is based on the one of the previous loop
				 * which is indeed the one that we will register if we prioritize the new one
				 * so it is coherent
				 * so even if it changes
				 * but we still make a copy of it in order to make sure nothing changes bcz of this current loop
				 * 
				 * (note also that this main comparing can also be the compared of this new subconsciousness if magnetization on present happened)
				 */
				//we decide of where to merge the newel depending on where it begins in the present (before or after comparing)
				ResultBeginNewEl beginNewEl = decideBeginNewEl(path_present_content, comparing_present_content, new_present_content);
				//we begin to merge el with path_comparing or comparing alone depending on above
				Ensemble new_el = mergeNewElWithPresent(beginNewEl.new_el_tmp, beginNewEl.beginning_new_comparing);
				/*
				 * note that here it is possible that el of main comparing = -1
				 * so in that case we'll have el and elel = -1 so it will have to be updated in the Register algorithm if prioritization happens
				 */
				this.comparing.setEl(new_el);
				//
				Logs.log(
						(
							(comparing.getEl() != null) ? 
							("new_el: "+comparing.getEl().getContent()+
							", new_el_id: "+comparing.getEl().getId())
							:
							"new_el: null"
						)+
						(
							(comparing.getElel() != null) ? 
							(", new_el_el: "+comparing.getElel().getContent()+
							", new_el_el_id: "+comparing.getElel().getId())
							:
							"new_elel: null"
						)
					);
				Logs.close_log();
				Logs.close_log();
			}
			//
			Logs.close_log();
		}
		/*
		 * else if it is right at the beginning of the current el_comparing (==)
		 * (can only happen in the case of a normal magnetization and not on the present, cf. bellow for more explanations)
		 */
		else {
			Logs.log("we extended to the end of main_comparing_el");
			/*
			 * then we set el to the elel of comparing
			 * and elel to the el of elel of the comparing
			 */
			comparing.setExtendedOn(ExtendedOn.ON_EL);
			//
			Ensemble main_comparing_elel = Main.consciousness.getComparing().getElel();
			Ensemble main_comparing_elelel = null;
			this.comparing.setEl(main_comparing_elel);
			if(main_comparing_elel != null) main_comparing_elelel = main_comparing_elel.findEl();
			this.comparing.setElel(main_comparing_elelel);
			//
			Logs.log(
					(
						(comparing.getEl() != null) ? 
						("new_el: "+comparing.getEl().getContent()+
						", new_el_id: "+comparing.getEl().getId())
						:
						"new_el: null"
					)+
					(
						(comparing.getElel() != null) ? 
						(", new_el_el: "+comparing.getElel().getContent()+
						", new_el_el_id: "+comparing.getElel().getId())
						:
						"new_elel: null"
					)
				);
			Logs.close_log();
			Logs.close_log();
		}
		//
		Logs.close_log();
	}
	
	/*
	 * 
	 */
	
	private ResultBeginNewEl decideBeginNewEl(String path_present_content, String comparing_present_content, String new_present_content) {
		Logs.log("we decide where the new_el begins");
		//
		int beginning_new_comparing;
		Ensemble new_el_tmp;
		//if we are before the comparing (so in its el)
		if(new_present_content.length() > comparing_present_content.length()) {
			Logs.log("we extended before the main_comparing so we'll merge new_el with main_comparing_el and set elel to main_comparing_elel");
			//
			comparing.setExtendedOn(ExtendedOn.BEFORE_EM);
			//
			beginning_new_comparing = path_present_content.length()-new_present_content.length();
			new_el_tmp = CopyObjects.copyArrayListEnsemble(Main.consciousness.getComparing().getEl());
			this.comparing.setElel((Main.consciousness.getComparing().getElel() != null) ? Main.consciousness.getComparing().getElel() : null);
			//
			Logs.close_log();
		}
		/*
		 * else if this is after the comparing (so in comparing) 
		 * (because if it was equal then we would be in the above condition from before)
		 */
		else {
			Logs.log("we extended after the main_comparing so we'll merge new_el with main_comparing and set elel to main_comparing_el");
			//
			comparing.setExtendedOn(ExtendedOn.AFTER_EM);
			//
			beginning_new_comparing = comparing_present_content.length()-new_present_content.length();
			new_el_tmp = CopyObjects.copyArrayListEnsemble(Main.consciousness.getComparing());
			this.comparing.setElel(Main.consciousness.getComparing().getEl());
			//
			Logs.close_log();
		}
		//
		Logs.close_log();
		//
		return new ResultBeginNewEl(beginning_new_comparing, new_el_tmp);
	}

	private Ensemble mergeNewElWithPresent(Ensemble new_el_tmp, int beginning_new_comparing) {
		Logs.log("we merge the new_el");
		Ensemble new_el = new Ensemble();
		//
		for(int i=0; i<new_el_tmp.size(); i++) {
			Logs.log("element: "+new_el_tmp.get(i).getContent()+", position: "+new_el_tmp.get(i).getPosition());
			//if the element is after we remove it (we also remove empty elements)
			if(new_el_tmp.get(i).getPosition()+new_el_tmp.get(i).getContent().length() <= beginning_new_comparing && 
					!new_el_tmp.get(i).getContent().equals("")) {
				Logs.log("we add it bcz it is before");
				Logs.close_log();
				//
				new_el.add(new_el_tmp.get(i));
			}
			//else if overlapping
			else if(new_el_tmp.get(i).getPosition() < beginning_new_comparing &&
					new_el_tmp.get(i).getPosition()+new_el_tmp.get(i).getContent().length() > beginning_new_comparing) {
				//
				int overlap = new_el_tmp.get(i).getPosition()+new_el_tmp.get(i).getContent().length() - beginning_new_comparing;
				Element eDiff = new Element(new_el_tmp.get(i).getContent().substring(0, new_el_tmp.get(i).getContent().length()-overlap), new_el_tmp.get(i).getPosition());
				new_el.add(eDiff);
				//
				Logs.log("It's overlapping so we add a differentiation of it: "+eDiff.getContent());
				Logs.close_log();
			}
			/*
			 * else it is after so we break
			 * and we have to not forget to update the element if we register it later in prioritization
			 * (done in Register.registerComparing())
			 */
			else {
				Logs.close_log();
				break;
			}
			Logs.close_log();
		}
		//
		new_el.actualize_content();
		//
		Logs.close_log();
		//
		return new_el;
	}
	
	/*
	 * 
	 */

	public void refresh() {
		Logs.log("refresh...");
		//
		super.compare();
		//
		Logs.close_log();
	}
	
	/*
	 * when we extend it cannot be more than the size of the comparing in the present
	 * and if it's a magnetization on present it cannot be more than the size of the comparing-1
	 * 
	 * so for example if we have:
	 * present comparing = "aaaaa"
	 * new carac = "a"
	 * then if magnetization on present the maximum extension would be:
	 * 	- magnetizing on the last "a" of the current comparing
	 *  - and extending it to the previous 4 other "a"
	 *  so the two strings would be of size 5 each (-1 for the new one because we don't count the new carac) => so 4 and 5
	 *    
	 *  and in the case of a normal magnetization
	 *  it can extend only to the max of 5 a if in db there is a string of 6 a like that: "aaaaaa"
	 *  where the 5 first are the extension and the last 6th one the one we magnetized to
	 */
	private void extensionTooLongException(String a, String b) {
		try {
			/*
			 * in order to know if we're in the cas of a magnetization on present we look at the id of pathinit
			 * it can only be -1 if this is not registered, meaning that this is the present
			 */
			if(b.length() > a.length() ||
				(b.length() == a.length() && this.compared.getPathInit().getId() == -1)) throw new ExtensionTooLongException();
		}
		catch(ExtensionTooLongException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	private void noMatchInPathException() {
		try {
			throw new NoMatchInPathException();
		}
		catch(NoMatchInPathException e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	/*
	 * 
	 */

	private class ResultBeginNewEl {
		
		public int beginning_new_comparing;
		public Ensemble new_el_tmp;
		
		public ResultBeginNewEl(int beginning_new_comparing, Ensemble new_el_tmp) {
			this.beginning_new_comparing = beginning_new_comparing;
			this.new_el_tmp = new_el_tmp;
		}
		
	}
	
}
