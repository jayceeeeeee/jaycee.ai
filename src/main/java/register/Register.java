package register;

import java.io.IOException;

import org.json.JSONObject;

import consciousness.Compared;
import consciousness.Comparing;
import consciousness.Consciousness;
import consciousness.Subconsciousness;
import consciousness.tools.EnsembleComparison.ExtendedOn;
import db.operations.JSONManipulation;
import db.structure.Ensemble;
import db.structure.Path;
import logs.Logs;
import main.Main;
import reflexion.tools.CauseConsequence;
import register.tools.BulkRegister;
import tools.ReadFile;

public class Register {
	
	/*
	 * 
	 */
	private Consciousness consciousness;
	//if it's not null we'll have to update potentially the elel of its comparing with the el of the consciousness comparing
	private Subconsciousness subconsciousness;
	private BulkRegister bulkRegister;
	/*
	 * for ease of use
	 */
	private Comparing comparing;
	private Compared compared;
	private int iFirstElementVirtual = -1;
	/*
	 * 
	 */
	
	public Register(Consciousness consciousness, Subconsciousness subconsciousness) {
		this.subconsciousness = subconsciousness;
		this.consciousness = consciousness;
		this.comparing = consciousness.getComparing();
		this.compared = consciousness.getCompared();
		this.iFirstElementVirtual = comparing.getIFirstElementAfterCursorStrict();
	}
	
	/*
	 * for testing
	 */
	
	public static void main(String[] args) {
		Consciousness c = example5();
		//print the ensembles just for visualizing
		for(CauseConsequence cc : c.getAllCLs()) {
			System.out.println(cc);
		}
		System.out.println("Comparing: "+c.getComparing().size()+" elements");
		System.out.println(c.getComparing().get_logs_elements());
		System.out.println("Compared: "+c.getCompared().size()+" elements");
		System.out.println(c.getCompared().get_logs_elements());
		//close client
		try {
			Main.client.getClient()._transport().close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private static Consciousness example5() {
		Consciousness c = new Consciousness();
		JSONObject compared_init_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/compared_init.json"));
		JSONObject compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/compared.json"));
		JSONObject compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/compared_el.json"));
		JSONObject compared_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/compared_el_el.json"));
		//JSONObject comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/comparing_el.json"));
		//JSONObject comparing_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/comparing_el_el.json"));
		//JSONObject path_compared_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/paths/path_compared_els.json"));
		//JSONObject path_comparing_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/paths/path_comparing_els.json"));
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/comparing.json"));
		JSONObject sub_comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/sub_comparing.json"));
		JSONObject sub_comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/sub_comparing_el.json"));
		JSONObject sub_compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/sub_compared_el.json"));
		JSONObject sub_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/sub_compared.json"));
		JSONObject ensemble_pointed_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/ensembles/ensemble_pointed.json"));
		JSONObject pathinit_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/paths/pathinit_compared.json"));
		JSONObject pathinit_sub_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/paths/pathinit_sub_compared.json"));
		JSONObject list_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/lists/list_1.json"));
		JSONObject list_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/lists/list_2.json"));
		JSONObject list_3_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/lists/list_3.json"));
		JSONObject list_4_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/lists/list_4.json"));
		JSONObject list_5_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/lists/list_5.json"));
		JSONObject cl_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/cls/cl_1.json"));
		JSONObject cl_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_with_cls_example/cls/cl_2.json"));
		Compared compared = new Compared(JSONManipulation.fromJSONToEnsembleFake(compared_jo));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		c.setCompared(compared);
		c.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getCompared().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.setComparing(comparing);
		c.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getComparing().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_compared_jo));
		//sub
		Subconsciousness s = new Subconsciousness();
		s.setCompared(new Compared(JSONManipulation.fromJSONToEnsembleFake(sub_compared_jo)));
		s.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(sub_compared_el_jo));
		s.getCompared().setElel(c.getComparing().getEl());
		s.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_sub_compared_jo));
		s.setComparing(new Comparing(JSONManipulation.fromJSONToEnsembleFake(sub_comparing_jo)));
		s.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(sub_comparing_el_jo));
		s.getComparing().setElel(c.getComparing().getEl());
		//cls
		CauseConsequence cc_1 = new CauseConsequence(1, 2, JSONManipulation.fromJSONToCLFake(cl_1_jo));
		CauseConsequence cc_2 = new CauseConsequence(3, 4, JSONManipulation.fromJSONToCLFake(cl_2_jo));
		c.getAllCLs().add(cc_1);
		c.getAllCLs().add(cc_2);
		//init db
		Main.init();
		//register
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, compared_el_jo);
		Main.client.indexDocJson(Main.indexEnsemble, compared_el_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_el_jo);
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		Main.client.indexDocJson(Main.indexEnsemble, ensemble_pointed_jo);
		//Main.client.indexDocJson(Main.indexPath, path_comparing_els_jo);
		//Main.client.indexDocJson(Main.indexPath, path_compared_els_jo);
		Main.client.indexDocJson(Main.indexList, list_1_jo);
		Main.client.indexDocJson(Main.indexList, list_2_jo);
		Main.client.indexDocJson(Main.indexList, list_3_jo);
		Main.client.indexDocJson(Main.indexList, list_4_jo);
		Main.client.indexDocJson(Main.indexList, list_5_jo);
		Main.client.indexDocJson(Main.indexCL, cl_2_jo);
		//
		Main.refresh_client();
		//
		Register register = new Register(c, s);
		register.start();
		//printing sub
		String sub_comparing = "Sub Comparing:\n";
		String sub_compared = "Sub Compared:\n";
		for(int i=0; i<s.getComparing().size(); i++) {
			sub_comparing += s.getComparing().get(i).getContent()+"-"+s.getComparing().get(i).getId()+",";
			sub_compared += s.getCompared().get(i).getContent()+"-"+s.getCompared().get(i).getId()+",";
		}
		String sub_comparing_el = "Sub Comparing el:\n";
		for(int i=0; i<s.getComparing().getEl().size(); i++) {
			sub_comparing_el += s.getComparing().getEl().get(i).getContent()+"-"+s.getComparing().getEl().get(i).getId()+",";
		}
		String sub_compared_el = "Sub Compared el:\n";
		for(int i=0; i<s.getCompared().getEl().size(); i++) {
			sub_compared_el += s.getCompared().getEl().get(i).getContent()+"-"+s.getCompared().getEl().get(i).getId()+",";
		}
		System.out.println(sub_comparing);
		System.out.println(sub_compared);
		System.out.println(sub_comparing_el);
		System.out.println(sub_compared_el);
		System.out.println("sub_comparing_elel_id: "+s.getComparing().getElel().getId());
		System.out.println("sub_compared_elel_id: "+s.getCompared().getElel().getId());
		//
		return c;
	}
	
	@SuppressWarnings("unused")
	private static Consciousness example4() {
		Consciousness c = new Consciousness();
		JSONObject compared_init_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/compared_init.json"));
		JSONObject compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/compared.json"));
		JSONObject compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/compared_el.json"));
		JSONObject compared_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/compared_el_el.json"));
		//JSONObject comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/comparing_el.json"));
		//JSONObject comparing_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/comparing_el_el.json"));
		//JSONObject path_compared_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/paths/path_compared_els.json"));
		//JSONObject path_comparing_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/paths/path_comparing_els.json"));
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/comparing.json"));
		JSONObject sub_comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/sub_comparing.json"));
		JSONObject sub_comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/sub_comparing_el.json"));
		JSONObject sub_compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/sub_compared_el.json"));
		JSONObject sub_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/ensembles/sub_compared.json"));
		JSONObject pathinit_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/paths/pathinit_compared.json"));
		JSONObject pathinit_sub_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/paths/pathinit_sub_compared.json"));
		JSONObject list_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/lists/list_1.json"));
		JSONObject list_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/lists/list_2.json"));
		JSONObject list_3_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/lists/list_3.json"));
		JSONObject list_4_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/lists/list_4.json"));
		JSONObject list_5_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_subconsciousness_example/lists/list_5.json"));
		Compared compared = new Compared(JSONManipulation.fromJSONToEnsembleFake(compared_jo));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		c.setCompared(compared);
		c.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getCompared().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.setComparing(comparing);
		c.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getComparing().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_compared_jo));
		//sub
		Subconsciousness s = new Subconsciousness();
		s.setCompared(new Compared(JSONManipulation.fromJSONToEnsembleFake(sub_compared_jo)));
		s.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(sub_compared_el_jo));
		s.getCompared().setElel(c.getComparing().getEl());
		s.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_sub_compared_jo));
		s.setComparing(new Comparing(JSONManipulation.fromJSONToEnsembleFake(sub_comparing_jo)));
		s.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(sub_comparing_el_jo));
		s.getComparing().setElel(c.getComparing().getEl());
		//init db
		Main.init();
		//register
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, compared_el_jo);
		Main.client.indexDocJson(Main.indexEnsemble, compared_el_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_el_jo);
		Main.client.indexDocJson(Main.indexPath, pathinit_compared_jo);
		//Main.client.indexDocJson(Main.indexPath, path_comparing_els_jo);
		//Main.client.indexDocJson(Main.indexPath, path_compared_els_jo);
		Main.client.indexDocJson(Main.indexList, list_1_jo);
		Main.client.indexDocJson(Main.indexList, list_2_jo);
		Main.client.indexDocJson(Main.indexList, list_3_jo);
		Main.client.indexDocJson(Main.indexList, list_4_jo);
		Main.client.indexDocJson(Main.indexList, list_5_jo);
		//
		Main.refresh_client();
		//
		Register register = new Register(c, s);
		register.start();
		//printing sub
		String sub_comparing = "Sub Comparing:\n";
		String sub_compared = "Sub Compared:\n";
		for(int i=0; i<s.getComparing().size(); i++) {
			sub_comparing += s.getComparing().get(i).getContent()+"-"+s.getComparing().get(i).getId()+",";
			sub_compared += s.getCompared().get(i).getContent()+"-"+s.getCompared().get(i).getId()+",";
		}
		String sub_comparing_el = "Sub Comparing el:\n";
		for(int i=0; i<s.getComparing().getEl().size(); i++) {
			sub_comparing_el += s.getComparing().getEl().get(i).getContent()+"-"+s.getComparing().getEl().get(i).getId()+",";
		}
		String sub_compared_el = "Sub Compared el:\n";
		for(int i=0; i<s.getCompared().getEl().size(); i++) {
			sub_compared_el += s.getCompared().getEl().get(i).getContent()+"-"+s.getCompared().getEl().get(i).getId()+",";
		}
		System.out.println(sub_comparing);
		System.out.println(sub_compared);
		System.out.println(sub_comparing_el);
		System.out.println(sub_compared_el);
		System.out.println("sub_comparing_elel_id: "+s.getComparing().getElel().getId());
		System.out.println("sub_compared_elel_id: "+s.getCompared().getElel().getId());
		//
		return c;
	}
	
	@SuppressWarnings("unused")
	private static Consciousness example3() {
		Consciousness c = new Consciousness();
		JSONObject compared_init_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/compared_init.json"));
		JSONObject compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/compared.json"));
		JSONObject compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/compared_el.json"));
		JSONObject compared_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/compared_el_el.json"));
		//JSONObject comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/comparing_el.json"));
		//JSONObject comparing_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/comparing_el_el.json"));
		JSONObject path_compared_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/paths/path_compared_els.json"));
		//JSONObject path_comparing_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/paths/path_comparing_els.json"));
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/ensembles/comparing.json"));
		JSONObject pathinit_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/paths/pathinit_compared.json"));
		JSONObject list_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/lists/list_1.json"));
		JSONObject list_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/lists/list_2.json"));
		JSONObject list_3_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/lists/list_3.json"));
		JSONObject list_4_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/lists/list_4.json"));
		JSONObject list_5_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_on_present_1_example/lists/list_5.json"));
		Compared compared = new Compared(JSONManipulation.fromJSONToEnsembleFake(compared_jo));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		c.setCompared(compared);
		c.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getCompared().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.setComparing(comparing);
		c.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		c.getComparing().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_compared_jo));
		//init db
		Main.init();
		//register
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		Main.client.indexDocJson(Main.indexEnsemble, compared_el_jo);
		Main.client.indexDocJson(Main.indexEnsemble, compared_el_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_el_jo);
		Main.client.indexDocJson(Main.indexPath, pathinit_compared_jo);
		//Main.client.indexDocJson(Main.indexPath, path_comparing_els_jo);
		Main.client.indexDocJson(Main.indexPath, path_compared_els_jo);
		Main.client.indexDocJson(Main.indexList, list_1_jo);
		Main.client.indexDocJson(Main.indexList, list_2_jo);
		Main.client.indexDocJson(Main.indexList, list_3_jo);
		Main.client.indexDocJson(Main.indexList, list_4_jo);
		Main.client.indexDocJson(Main.indexList, list_5_jo);
		//
		Main.refresh_client();
		//
		Register register = new Register(c, null);
		register.start();
		//
		return c;
	}
	
	@SuppressWarnings("unused")
	private static Consciousness example2() {
		Consciousness c = new Consciousness();
		JSONObject compared_init_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/compared_init.json"));
		JSONObject compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/compared.json"));
		JSONObject compared_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/compared_el.json"));
		//JSONObject compared_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/compared_el_el.json"));
		JSONObject comparing_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/comparing_el.json"));
		//JSONObject comparing_el_el_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/comparing_el_el.json"));
		JSONObject path_compared_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/paths/path_compared_els.json"));
		JSONObject path_comparing_els_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/paths/path_comparing_els.json"));
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/ensembles/comparing.json"));
		JSONObject pathinit_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/paths/pathinit_compared.json"));
		JSONObject list_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/lists/list_1.json"));
		JSONObject list_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/lists/list_2.json"));
		JSONObject list_3_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/lists/list_3.json"));
		JSONObject list_4_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/lists/list_4.json"));
		JSONObject list_5_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_with_el_example/lists/list_5.json"));
		Compared compared = new Compared(JSONManipulation.fromJSONToEnsembleFake(compared_jo));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		c.setCompared(compared);
		c.getCompared().setEl(JSONManipulation.fromJSONToEnsembleFake(compared_el_jo));
		//c.getCompared().setElel(JSONManipulation.fromJSONToEnsembleFake(compared_el_el_jo));
		c.setComparing(comparing);
		c.getComparing().setEl(JSONManipulation.fromJSONToEnsembleFake(comparing_el_jo));
		//c.getComparing().setElel(JSONManipulation.fromJSONToEnsembleFake(comparing_el_el_jo));
		c.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_compared_jo));
		//init db
		Main.init();
		//register
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, compared_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, compared_el_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_jo);
		//Main.client.indexDocJson(Main.indexEnsemble, comparing_el_el_jo);
		Main.client.indexDocJson(Main.indexPath, pathinit_compared_jo);
		Main.client.indexDocJson(Main.indexPath, path_comparing_els_jo);
		Main.client.indexDocJson(Main.indexPath, path_compared_els_jo);
		Main.client.indexDocJson(Main.indexList, list_1_jo);
		Main.client.indexDocJson(Main.indexList, list_2_jo);
		Main.client.indexDocJson(Main.indexList, list_3_jo);
		Main.client.indexDocJson(Main.indexList, list_4_jo);
		Main.client.indexDocJson(Main.indexList, list_5_jo);
		//
		Main.refresh_client();
		//
		Register register = new Register(c, null);
		register.start();
		//
		return c;
	}
	
	@SuppressWarnings("unused")
	private static Consciousness example1() {
		Consciousness c = new Consciousness();
		JSONObject compared_init_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/ensembles/compared_init.json"));
		JSONObject compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/ensembles/compared.json"));
		JSONObject comparing_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/ensembles/comparing.json"));
		JSONObject pathinit_compared_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/paths/pathinit_compared.json"));
		JSONObject list_1_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/lists/list_1.json"));
		JSONObject list_2_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/lists/list_2.json"));
		JSONObject list_3_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/lists/list_3.json"));
		JSONObject list_4_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/lists/list_4.json"));
		JSONObject list_5_jo = new JSONObject(ReadFile.fromFileToString("./tests_jsons/register_without_el_example/lists/list_5.json"));
		Compared compared = new Compared(JSONManipulation.fromJSONToEnsembleFake(compared_jo));
		Comparing comparing = new Comparing(JSONManipulation.fromJSONToEnsembleFake(comparing_jo));
		c.setCompared(compared);
		c.setComparing(comparing);
		c.getCompared().setPathInit(JSONManipulation.fromJSONToPathFake(pathinit_compared_jo));
		//init db
		Main.init();
		//register
		Main.client.indexDocJson(Main.indexEnsemble, compared_init_jo);
		Main.client.indexDocJson(Main.indexPath, pathinit_compared_jo);
		Main.client.indexDocJson(Main.indexList, list_1_jo);
		Main.client.indexDocJson(Main.indexList, list_2_jo);
		Main.client.indexDocJson(Main.indexList, list_3_jo);
		Main.client.indexDocJson(Main.indexList, list_4_jo);
		Main.client.indexDocJson(Main.indexList, list_5_jo);
		//
		Main.refresh_client();
		//
		Register register = new Register(c, null);
		register.start();
		//
		return c;
	}
	
	/*
	 * 
	 */
	
	public void start() {
		Logs.log("we start the registration");
		//we init a bulkregister for the end
		bulkRegister = new BulkRegister(this);
		//we register the compared (except if this is the very beginning and didn't have any compared for the first comparing)
		Path path_compared = null;
		if(compared.getPathInit() != null) {
			path_compared = registerCompared();
		}
		//we register the comparing
		Path path_comparing = registerComparing(path_compared);
		//change elel of the subconsciousness comparing and compared if = -1 (happens when registering two times after prioritization)
		UpdateSubconsciousness updateSubconsciousness = new UpdateSubconsciousness(this, path_comparing);
		updateSubconsciousness.start();
		//we register in db everything we stacked
		bulkRegister.commit();
		//
		Logs.close_log();
	}

	/*
	 * note that this function and registercomparing are almost the same
	 */
	private Path registerCompared() {
		Logs.log("registering the compared");
		//
		Ensemble el = compared.getEl();
		boolean el_is_new = false;
		/*
		 * Reminder: em=comparing
		 */
		Logs.log("trying to register el first: "+(el == null ? el : el.getContent()+", id: "+el.getId()));
		Logs.close_log();
		/*
		 * if el is new bcz we diffed it, then we have to create a new path based on him as an em as well
		 * so we register el (without adding charges on reused elements and adding normal charges on diffed one if there is)
		 * 
		 * note that this is impossible also that this el we're registering is a duplicate of the el of the comparing too 
		 * if it was magnetized on the present
		 * the reason is that when a magnetization on present happen it cannot be fully extended
		 * there will always be a diffed el (cf. Subconsciousness for more details)
		 */
		RegisterEnsemble registerEnsemble = new RegisterEnsemble(
				this, 
				el, 
				(compared.getElel() == null) ? -1 : compared.getElel().getId());
		//
		if(el != null && 
				registerEnsemble.start()) {
			//
			Logs.log("we have a diffed el so we register a new path based on it, el_id: "+el.getId());
			//
			el_is_new = true;
			/*
			 * create a new path with el as an em and elel as its el (it can be null if first ensemble)
			 * note that here elel is normally already registered from before and doesn't have to be processed in any way here
			 */
			Path path = new Path(compared.getElel(), el);
			//register the new path (no need to register its ensembles or add charges since they are only reused)
			bulkRegister.registerPath(path);
			//
			Logs.close_log();
			
		}
		//else that means it's not new bcz the comparing was perfectly corresponding to the compared's em so no need to do anything (not even add charge)
		//
		Logs.log("We register the compared, id: "+compared.getId()+", content: "+compared.getContent());
		//we register em if its new or at least add charges if not
		registerEnsemble = new RegisterEnsemble(this, compared, (el == null) ? -1 : el.getId());
		boolean em_is_new = registerEnsemble.start();
		//
		Logs.close_log();
		Logs.log("we register the new path if at least el or em was new, el_new: "+el_is_new+", em_new: "+em_is_new+", compared_id: "+compared.getId());
		/*
		 * and finally we register the new path (not necessarily pathNew if el became null in cutconsciousness - see above)
		 * only if something changed of course
		 */
		Path path = new Path(el, compared);
		if(el_is_new || em_is_new) bulkRegister.registerPath(path);
		else path.setId(compared.getPathInit().getId());
		//
		Logs.close_log();
		Logs.close_log();
		//
		return path;
	}

	/*
	 * 
	 */
	private Path registerComparing(Path path_compared) {
		Logs.log("registering the comparing");
		//
		Ensemble el = comparing.getEl();
		/*
		 * Reminder: em=comparing
		 */
		Logs.log("trying to register el first: "+(el == null ? el : el.getContent()+", id: "+el.getId()));
		Logs.close_log();
		/*
		 * checking if el has some correspondance with previous path_compared
		 * and if it is exactly corresponding to el_path_compared then it will be a duplicate so we don't register
		 * 	so no need to try to register it, because if we do it will count it as new as it is not in the bdd yet
		 */
		boolean el_duplicate = updateElComparing(path_compared);
		if(!el_duplicate) {
			/*
			 * if el is new && not null (can be null if first ensemble) bcz we diffed it, then we have to create a new path based on him as an em as well
			 * so we register el (without adding charges on reused elements and adding normal charges on diffed one if there is)
			 * 
			 * note that here it is impossible that we duplicate this comparing with the previous compared
			 * even if it was a magnetization on present
			 * because in this case, even if the comparing can extend fully to the compared, it still has its first char from which it extended that won't belong to it
			 * and also we don't want to have elements of comparing belonging to its compared, this would be like a magnetization on yourself
			 * and same for its el, it cannot be the duplicate of the compared either since if we're in that case again
			 * that means that there is an overlapping already or else we would have terminate it already in the Main loop
			 * 
			 * so now last the case where because of a magnetization in present
			 * the previously registered compared has common elements with this el of the comparing we want to register now
			 * (we don't care about the comparing itself as like said in updateSubconsciousness we cannot magnetize on ourself 
			 * 	so elements from comparing need to be different from elements from compared even if they are technically overlapping)
			 * (impossible for the el of the compared also to overlap anything since once again the comparing cannot extend beyond itself)
			 */
			RegisterEnsemble registerEnsemble = new RegisterEnsemble(
					this, 
					el, 
					(comparing.getElel() == null) ? -1 : comparing.getElel().getId());
			//
			if(el != null && 
					registerEnsemble.start()) {
				//
				Logs.log("we have a diffed el so we create a new path based on it, elel: "+((comparing.getElel() == null) ? null : comparing.getElel().getId()));
				/*
				 * create a new path with el as an em and elel as its el (it can be null if first ensemble)
				 * note that here elel is normally already registered from before and doesn't have to be processed in any way here
				 */
				Path path = new Path(comparing.getElel(), el);
				//register the new path (no need to register its ensembles or add charges since they are only reused)
				bulkRegister.registerPath(path);
				//
				Logs.close_log();
			}
		}
		//else that means that it's not new because we extended fully the comparing (cannot happen when magnetizing on present btw)
		//
		Logs.log("we register the comparing and the new path based on it (always new): content: "+comparing.getContent()+", id: "+comparing.getId());
		//we register the comparing ensemble (should always be new) (and we don't add as much importance on the future)
		RegisterEnsemble registerEnsemble = new RegisterEnsemble(this, comparing, (el == null) ? -1 : el.getId());
		registerEnsemble.start();
		//
		Logs.close_log();
		Logs.log("we register the new path (always new)");
		/*
		 * we register the new path with the comparing as an em and previous el as its el
		 * here we don't need to check if smthg changed bcz comparing is always new
		 */
		Path path = new Path(el, comparing);
		bulkRegister.registerPath(path);
		//
		Logs.close_log();
		Logs.close_log();
		//
		return path;
	}
	
	private boolean updateElComparing(Path path_compared) {
		Logs.log("we update el_comparing: "+
				(
					(comparing.getEl() == null) ?
					"comparing_el: null"
					:
					(comparing.getEl().getContent()+", id: "+
					comparing.getEl().getId())
				)
				);
		//
		boolean el_duplicate = false;
		Ensemble el = comparing.getEl();
		/*
		 * when magnetizing on present
		 * the el+compared we just registered can have some common elements with the el of the comparing
		 * we don't touch the comparing bcz otherwise elements of the comparing would be equal to those of the compared which is impossible
		 * 
		 * and note that even with the cutconsciousness algorithm
		 * el of compared and el of comparing are not necessarily the same
		 * because even if the comparing magnetize on itself it won't necessarily be extended 
		 * and the part of the compared we keep might just be the future of the new comparing, not its past
		 * 
		 * also it is important to do this algorithm before trying to register the el as it can be a duplicate otherwise
		 * so the function isnew() will work correctly
		 */
		if(path_compared != null && el != null && compared.getPathInit().getId() == -1) {
			Logs.log("it was a magnetization on present");
			/*
			 * if el is exactly same as el of path compared because it has been extended on comparing exactly
			 * then we just copy it
			 */
			if(consciousness.getComparing().getExtendedOn() == ExtendedOn.ON_EM) {
				Logs.log("el is same as el from compared so we just copy it entirely and say that this is a duplicate: "+
						path_compared.getEl().getContent()+
						", id: "+path_compared.getEl().getId());
				//
				comparing.setEl(path_compared.getEl());
				el = comparing.getEl();
				el_duplicate = true;
				//
				Logs.close_log();
			}
			/*
			 * else if el is not the elel of path_compared 
			 * (because otherwise it was registered already so nothing to do, it will be considered as NOT NEW after in the registration anw)
			 * then we try to merge with either el or em of path compared
			 */
			else if(consciousness.getComparing().getExtendedOn() != ExtendedOn.ON_EL) {
				Logs.log("el is diffed so we see if the el has common elements with previous registered path compared, extendedOn: "+
						consciousness.getComparing().getExtendedOn());
				//we search for elements to copy
				Ensemble ensemble_to_copy;
				if(consciousness.getComparing().getExtendedOn() == ExtendedOn.AFTER_EM) {
					Logs.log("extended AFTER_EM so we will merge with path_compared_em (compared): "+path_compared.getEmTxt());
					//
					ensemble_to_copy = path_compared.getEm();
					//
					Logs.close_log();
				}
				//else if BEFORE_EM
				else {
					Logs.log("extended BEFORE_EM so we will merge with path_compared_el (compared_el): "+path_compared.getElTxt());
					//
					ensemble_to_copy = path_compared.getEl();
					//
					Logs.close_log();
				}
				//
				for(int i=0; i<Math.min(ensemble_to_copy.size(), el.size()); i++) {
					//
					Logs.log("element path_compared: "+ensemble_to_copy.get(i).getContent()+", el_element: "+el.get(i).getContent());
					//if the two elements are the same
					if(ensemble_to_copy.get(i).getPosition() == el.get(i).getPosition() &&
							ensemble_to_copy.get(i).getContent().equals(el.get(i).getContent())) {
						//
						Logs.log("we found a common element: id: "+ensemble_to_copy.get(i).getId()+", txt: "+ensemble_to_copy.get(i).getContent());
						//then we copy it
						el.set(i, ensemble_to_copy.get(i));
						//
						Logs.close_log();
					}
					//
					Logs.close_log();
				}
				//
				Logs.close_log();
			}
			//else it was not a magnetization on present
			Logs.close_log();
		}
		//
		Logs.close_log();
		//
		return el_duplicate;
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

	public int getIFirstElementVirtual() {
		return iFirstElementVirtual;
	}

	public void setIFirstElementVirtual(int iFirstElementVirtual) {
		this.iFirstElementVirtual = iFirstElementVirtual;
	}

	public Subconsciousness getSubconsciousness() {
		return subconsciousness;
	}

	public void setSubconsciousness(Subconsciousness subconsciousness) {
		this.subconsciousness = subconsciousness;
	}

	public BulkRegister getBulkRegister() {
		return bulkRegister;
	}

	public void setBulkRegister(BulkRegister bulkRegister) {
		this.bulkRegister = bulkRegister;
	}
	
}
