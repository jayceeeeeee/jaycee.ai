package reflexion.tools;

import java.util.function.Function;

import javax.script.ScriptEngine;
import javax.script.ScriptException;

import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import logs.Logs;

public abstract class RatioFunction {
	
	@SuppressWarnings("unchecked")
	public static Double executeFunctionFromString(String function, int x) {
		Logs.log("we execute function: "+function+", with x: "+x);
		//
		Double result = null;
		ScriptEngine engine = new NashornScriptEngineFactory().getScriptEngine();
		try {
			Function<Integer, Double> f;
			f = (Function<Integer, Double>)engine.eval("new java.util.function.Function(function(x) "+function+")");
	        result = f.apply(x);
		} catch (ScriptException e) {
			e.printStackTrace();
		}
		//
		Logs.log("result: "+result);
		Logs.close_log();
		Logs.close_log();
		//
		return result;
	}
	
}
