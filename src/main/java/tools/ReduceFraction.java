package tools;

public abstract class ReduceFraction {
	
	public static int[] reduceFraction(int numerator, int denominator) {
	    int gcd = findGCD(numerator, denominator);
	    int reducedNumerator = numerator / gcd;
	    int reducedDenominator = denominator / gcd;
	    int[] result = {reducedNumerator, reducedDenominator};
	    return result;
	}

	private static int findGCD(int a, int b) {
	    if (b == 0) {
	        return a;
	    } else {
	        return findGCD(b, a % b);
	    }
	}
	
}
