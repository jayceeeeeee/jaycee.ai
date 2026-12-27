package reflexion;

import consciousness.Consciousness;
import logs.Logs;
import magnetization.Magnetization;
import reflexion.application.ApplyCL;

public class Emotions {
	
	public static double emotionalThreshold = 50.0; //emotional threshold above which Jaycee will feel negative emotions (cannot be set negative)
	public static enum Motion { //motion representing our wave/vibration (4 different states - cf. the theory to understand)
		UNKNOWN_POSITIVE, //from 0 to Threshold+ (binary code: 00)
		UNKNOWN_NEGATIVE, //from Threshold+ to 0 (binary code: 01)
		KNOWN_POSITIVE, //from 0 to Threshold- (binary code: 10)
		KNOWN_NEGATIVE //from Threshold- to 0 (binary code: 11)
	}
	public static Motion currentState = Motion.UNKNOWN_POSITIVE; //we always start by positive - this is the Source - God (cf.theory)
	
	/*
	 * emotional mechanism
	 */
	public static boolean compounds(Consciousness new_consciousness, ApplyCL applyCL) {
		Logs.log("testing compounding: initial: "+applyCL.getInitial_compounding());
		//we update the emotional impact and probability impact also (useful depending on the phase we're in - conscious or not)s
		new_consciousness.computeMotionAmplitude();
		new_consciousness.computeTotalProbability();
		boolean compounds = false;
		double new_compounding = 0.0;
		/*
		 * if in subconscious phase
		 * 
		 * we calculate if we're winning on the global probability of all CLs combined
		 * 	(test if allcls is null then it compounds anw)
		 * 
		 * here no T involved, we're in the rational part, and this part is only used in the subconscious part
		 * rationality is only a part of the global emotional process, like emotions, 
		 * but not two different parts with two different thresholds
		 * 
		 * (we also add the probability of the new CL as we didn't committed the changes yet in applyCL)
		 * 
		 * no need to test if we're removing the cl or not as it only happens in conscious phase
		 */
		if(applyCL.getSubconscious()) {
			new_compounding = new_consciousness.getTotalProbability() + 
					applyCL.getCc().getProbability();
			//
			if(new_compounding > applyCL.getInitial_compounding()) {
				//
				compounds = true;
			}
		}
		/*
		 * else if in conscious phase
		 * 
		 * we calculate if we're winning on the global emotional impact of the consciousness
		 * compared to the threshold T of course and the Motion we're in
		 * no need to use T here, we just need motion, as T is used after prioritization
		 * 
		 * (we also add the emotional impact of the new CL as we didn't committed the changes yet in applyCL)
		 * 
		 * here even in the case of removing a cl, the emotional impact has already taken this into account
		 */
		else if(!applyCL.getSubconscious()) {
			new_compounding = new_consciousness.getMotionAmplitude() + applyCL.getMotionAmplitudeConsequence();
			//if motion is 00 or 11
			if(currentState == Motion.UNKNOWN_POSITIVE || currentState == Motion.KNOWN_NEGATIVE) {
				//then we test if we're more positive than before
				compounds = (new_compounding < applyCL.getInitial_compounding());
			}
			//else if motion is 01 or 10
			else if(currentState == Motion.KNOWN_POSITIVE || currentState == Motion.UNKNOWN_NEGATIVE) {
				//then we test if we're more negative than before
				compounds = (new_compounding > applyCL.getInitial_compounding());
			}
		}
		//else, if we're here then that means it is not compounding in any way
		Logs.log("new_compounding: "+new_compounding+", current_state: "+currentState);
		Logs.close_log();
		Logs.close_log();
		//we return
		return compounds;
	}
	
	/*
	 * check if we are on the middle way (buddhism)
	 * meaning that we are below threshold in absolute value
	 * 
	 * also handles the motion of Jaycee
	 * 	indeed, this function is called before and after conscious reflexion
	 * 	which is where motion can be controlled by shifting
	 * 	so it is not dependant from threading and it will happen at each loop of the software
	 * 		so each loop will determine in which motion we are and where we should head inside the reflexion
	 * 		but outside conscious reflexion we don't care about motion anyway, 
	 * 		so this is why this place is the perfect one to handle motion (and the only one)
	 * 
	 * note that conscious reflexion can only happen when we are above T in AV, so in motion 01 and 11
	 * so it's not a problem changing motion here in this function even if conscious reflexion loops on it multiple times
	 * bcz as soon as we're in 00 or 10 it will stop anyway
	 */
	public static boolean solved(Consciousness consciousness) {
		//we update totalImportance
		consciousness.computeMotionAmplitude();
		consciousness.computeTotalProbability();
		//test state and change motion if needed
		checkStateAndMotion(consciousness);
		//
		Logs.log("is solved ? total: "+consciousness.getMotionAmplitude()+", T: "+Emotions.emotionalThreshold);
		Logs.close_log();
		//we return if solved or not
		return (Math.abs(consciousness.getMotionAmplitude()) < Emotions.emotionalThreshold);
	}
	
	/*
	 * like solved() but without all the updates and computations
	 */
	public static boolean isPositive(Consciousness consciousness) {
		return (Math.abs(consciousness.getMotionAmplitude()) < Emotions.emotionalThreshold);
	}
	
	private static void checkStateAndMotion(Consciousness consciousness) {
		/*
		 * now we test in which motion we are
		 * change in motion doesn't happen here, but indirectly through shifting
		 * 
		 * also note that sometimes we'll for example be in 00 code for motion,
		 * but our emotional impact will be below 0 and above -T, 
		 * but this doesn't mean that we should change motion as we cannot know which one it would be, 
		 * 	and also because we only change state based on T overflows, not based on nothing
		 * 	so we just keep assuming we're on the right phase of the wave
		 * 	and that's why conditions are different for states 01 and 10
		 * so in that kind of case we will keep the initial motion (here 00) and we will need a T overflow to start a new motion
		 * 	either flawlessly in 01 or by mirroring to the opposite directly in 11
		 * 
		 * note that we don't test 0 but limitY because the elements of the comparing will at least be of value limitY
		 * so if we want to change motion etc and make it faire for bothe sides of the X axis, we have to use this value and not 0
		 * and we can't put 0 in COmputeImportance instead of limitY because we have to consider the elements that are new
		 * in both comparing and compared
		 */
		if(currentState == Motion.UNKNOWN_NEGATIVE && 
				consciousness.getMotionAmplitude() >= Magnetization.limitY && consciousness.getMotionAmplitude() <= Emotions.emotionalThreshold) {
			//
			currentState = Motion.KNOWN_POSITIVE;
		}
		else if(consciousness.getMotionAmplitude() > Emotions.emotionalThreshold) {
			currentState = Motion.KNOWN_NEGATIVE;
		}
		else if(currentState == Motion.KNOWN_NEGATIVE && 
				consciousness.getMotionAmplitude() <= Magnetization.limitY && consciousness.getMotionAmplitude() >= -Emotions.emotionalThreshold) {
			//
			currentState = Motion.UNKNOWN_POSITIVE;
		}
		else if(consciousness.getMotionAmplitude() < -Emotions.emotionalThreshold) {
			currentState = Motion.UNKNOWN_NEGATIVE;
		}
		/*
		 * else that means we're below T and with no change in state, 
		 * either on the 0.0 baseline or on T, 
		 * so we keep on moving with same direction/motion
		 */
	}
}
