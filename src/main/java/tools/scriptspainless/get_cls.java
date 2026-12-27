package tools.scriptspainless;

public class get_cls {
	
}

/*
//{{START}}
double score = 0;
boolean filtered = (doc['max_charge'][0] <= params.origin-params.limitX);
if(filtered) score = doc['charges.id'].size()*params.limitY; 
else { 
	for (int i=0; i<doc['charges.id'].size(); i++) {
		score += doc['charges.sign'][i] * Math.max(params.limitY, Math.exp(-Math.log(2) * Math.abs((doc['charges.id'][i] - params.origin) / params.scale) * params.decay));
	}
}
return 1 / (1 + Math.exp(-score));
//{{STOP}}
*/