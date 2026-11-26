package pumping;

/* Role 2 - Pumping setup and witness selection.
 *
 * Assume L is regular, so the Pumping Lemma gives some p >= 1. We get to pick the
 * witness, and we pick w = 0^p 1^p: its first p symbols are all 0s, and |xy| <= p
 * keeps x and y inside that block, so y is always a block of 0s.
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

    /** The witness, with the two things we must check about it. */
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
