package pumping;

/**
 * Role 2 - Pumping Setup and Witness Selection.
 *
 * Proof by contradiction: assume L is regular. Then the Pumping Lemma gives a
 * pumping length p >= 1 such that EVERY w in L with |w| >= p can be split as
 * w = xyz with |y| > 0, |xy| <= p, and xy^j z in L for all j >= 0.
 *
 * We are free to pick ONE witness w (that is our move in the proof).
 * We pick w = 0^p 1^p because:
 *   - it is in L (p zeros, then p ones);
 *   - |w| = 2p >= p;
 *   - its first p symbols are all 0, and |xy| <= p forces x and y to live inside
 *     that block -- so y can only contain 0s. This is what makes the proof work
 *     for EVERY legal split, not just one.
 */
public final class Setup {

    public static final String ASSUMPTION =
            "Assume, for contradiction, that L is regular. "
            + "Then the Pumping Lemma for regular languages applies to L.";

    public static final String JUSTIFICATION =
            "w = 0^p 1^p is chosen so that its first p symbols are all 0s. "
            + "Since every legal split has |xy| <= p, both x and y lie inside that 0-block, "
            + "so y = 0^k with k >= 1 no matter how the split is made.";

    private Setup() {
    }

    /** The witness and the two obligations we must discharge for it. */
    public record Witness(int p, String w) {

        public boolean inLanguage() {
            return Language.isMember(w);
        }

        public boolean longEnough() {
            return w.length() >= p;
        }
    }

    public static Witness chooseWitness(int p) {
        if (p < 1) {
            throw new IllegalArgumentException("pumping length p must be >= 1");
        }
        return new Witness(p, Language.make(p));
    }
}
