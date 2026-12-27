package tools.scriptspainless;

public class add_charge_cl {
	
}

/*
//{{START}}
def charges = ctx._source['charges'];
for(int i=0; i<params.ids.size(); i++){
	if(params.ids[i] == ctx._source['id']){
		def max_charge = ctx._source['max_charge'];
		if(params.charges[i].id > max_charge) ctx._source['max_charge'] = params.charges[i].id;
		charges.add(params.charges[i]);
	}
}
//{{STOP}}
*/