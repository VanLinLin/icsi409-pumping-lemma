package pumping;

import java.util.ArrayList;
import java.util.List;

/**
 * Role 3 - Decomposition and Pumping Analysis.
 *
 * The Pumping Lemma only promises that SOME split w = xyz exists; we do not get
 * to choose it. So the proof must defeat EVERY split that satisfies
 *
 *     |y| > 0   and   |xy| <= p.
 *
 * For w = 0^p 1^p we enumerate all such splits. Writing |x| = i and |y| = k:
 *
 *     x = 0^i,  y = 0^k,  z = 0^(p-i-k) 1^p      with i >= 0, k >= 1, i + k <= p.
 *
 * Pumping with j gives  x y^j z = 0^(p + (j-1)k) 1^p.
 */
public final class Decomposition {

    public static final String PUMPED_FORM =
            "x y^j z = 0^(p + (j-1)k) 1^p   where k = |y| >= 1";

    private Decomposition() {
    }

    public record Split(String x, String y, String z) {

        public boolean valid(int p) {
            return !y.isEmpty() && x.length() + y.length() <= p;
        }

        public String pump(int j) {
            if (j < 0) {
                throw new IllegalArgumentException("j must be >= 0");
            }
            return x + y.repeat(j) + z;
        }

        /** Describe what y can contain. */
        public String yContents() {
            boolean hasZero = y.indexOf('0') >= 0;
            boolean hasOne = y.indexOf('1') >= 0;
            if (hasZero && !hasOne) {
                return "y = 0^" + y.length() + " (only 0s)";
            }
            if (hasOne && !hasZero) {
                return "y = 1^" + y.length() + " (only 1s)";
            }
            return "y = " + y + " (mixes 0s and 1s)";
        }
    }

    /** Every split w = xyz with |y| > 0 and |xy| <= p. */
    public static List<Split> allSplits(String w, int p) {
        List<Split> splits = new ArrayList<>();
        for (int i = 0; i <= p; i++) {                  // i = |x|
            for (int k = 1; k <= p - i; k++) {          // k = |y| >= 1, and i + k <= p
                if (i + k > w.length()) {
                    break;
                }
                splits.add(new Split(w.substring(0, i), w.substring(i, i + k), w.substring(i + k)));
            }
        }
        return splits;
    }

    /** Build the split with |x| = i and |y| = k (user-chosen case). */
    public static Split splitFromLengths(String w, int i, int k) {
        int xEnd = Math.min(i, w.length());
        int yEnd = Math.min(i + k, w.length());
        return new Split(w.substring(0, xEnd), w.substring(xEnd, yEnd), w.substring(yEnd));
    }

    /** Number of legal splits of 0^p 1^p: sum over i of (p - i) = p(p+1)/2. */
    public static int countSplits(int p) {
        return p * (p + 1) / 2;
    }

    /**
     * Pumping value. j = 2 pumps up (adds 0s); j = 0 pumps down (removes 0s).
     * Both work for this language because y is a non-empty block of 0s; any j != 1
     * changes #0 while #1 stays p.
     */
    public static int chooseJ(Integer requested) {
        if (requested == null) {
            return 2;
        }
        if (requested == 1) {
            throw new IllegalArgumentException(
                    "j = 1 gives back w itself and can never produce a contradiction");
        }
        if (requested < 0) {
            throw new IllegalArgumentException("j must be >= 0");
        }
        return requested;
    }
}
