package pumping;

import java.util.ArrayList;
import java.util.List;

import pumping.Decomposition.Split;
import pumping.Language.MembershipReport;

/**
 * Role 4 - Contradiction, Integration and Validation.
 *
 * For every legal split, check that the pumped string falls outside L and say why.
 * If ALL legal splits fail to pump, the Pumping Lemma's promise is broken, which
 * contradicts the assumption that L is regular.
 */
public final class Contradiction {

    private Contradiction() {
    }

    public record CaseResult(Split split, int j, String pumped, MembershipReport report) {

        public boolean violates() {
            return !report.member();
        }
    }

    public static CaseResult analyse(Split split, int j) {
        String pumped = split.pump(j);
        return new CaseResult(split, j, pumped, Language.check(pumped));
    }

    /** Pump every legal split; the proof succeeds only if every one violates L. */
    public static List<CaseResult> validateAll(String w, int p, int j) {
        List<CaseResult> results = new ArrayList<>();
        for (Split s : Decomposition.allSplits(w, p)) {
            results.add(analyse(s, j));
        }
        return results;
    }

    public static String explain(CaseResult c, int p) {
        int k = c.split().y().length();
        int zeros = p + (c.j() - 1) * k;
        String direction = c.j() > 1 ? "More" : "Fewer";
        return "y is k = " + k + " zero(s), so pumping with j = " + c.j()
                + " leaves #0 = p + (j-1)k = " + p + " + (" + c.j() + "-1)*" + k + " = " + zeros
                + " while #1 stays " + p + ". "
                + direction + " 0s than 1s, so the pumped string is not in L.";
    }

    public static String conclusion(boolean allViolate) {
        if (allViolate) {
            return "Every legal split fails to pump, contradicting the Pumping Lemma. "
                    + "Therefore the assumption is false: L = { 0^n 1^n | n >= 0 } is NOT regular.";
        }
        return "Some split pumped successfully -- this witness/j choice does not yield a "
                + "contradiction. (This should not happen for 0^p 1^p with j != 1.)";
    }
}
