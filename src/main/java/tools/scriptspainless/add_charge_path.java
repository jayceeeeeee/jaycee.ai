package tools.scriptspainless;

public class add_charge_path {
	
}

/*
//{{START}}
boolean em_escaped = false;
boolean el_escaped = false;
for(int i=0; i<params.ids_ensembles_escape.size(); i++){
	if(params.ids_ensembles_escape[i] == ctx._source['ensemble_middle.id']) em_escaped = true;
	else if(params.ids_ensembles_escape[i] == ctx._source['ensemble_left.id']) el_escaped = true;
}
if(!em_escaped || !el_escaped) {
	for(int i=0; i<params.ids.size(); i++){
		def element = null;
		if(!em_escaped) element = ctx._source['ensemble_middle.elements'].find(e -> e.id == params.ids[i]);
		if (element != null) {
			def charges = ctx._source['ensemble_middle.charges'];
			def max_charge = ctx._source['ensemble_middle.max_charge'];
			ctx._source['ensemble_middle.aggregated_elements'].get(element.key_aggregated).add(params.ids_charges[i]);
			charges.add(params.ids_charges[i]);
			if(params.ids_charges[i] > max_charge) ctx._source['ensemble_middle.max_charge'] = params.ids_charges[i];
		}
		else if(!el_escaped) {
			def max_charge = ctx._source['ensemble_left.max_charge'];
			element = ctx._source['ensemble_left.elements'].find(e -> e.id == params.ids[i]);
			if (element != null) {
				ctx._source['ensemble_left.aggregated_elements'].get(element.key_aggregated).add(params.ids_charges[i]);
				if(params.ids_charges[i] > max_charge) ctx._source['ensemble_left.max_charge'] = params.ids_charges[i];
			}
		}
	}
}
//{{STOP}}
*/