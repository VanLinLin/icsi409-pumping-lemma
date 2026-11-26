package pumping;

import java.util.List;

import pumping.Contradiction.CaseResult;
import pumping.Decomposition.Split;
import pumping.Language.MembershipReport;

/**
 * Tests for all four project roles. No third-party test framework is used, so the
 * suite runs with nothing but a JDK:
 *
 *     java -cp out pumping.PumpingTests
 *
 * Exit status is 0 when every test passes and 1 otherwise.
 */
public final class PumpingTests {

    private static int passed = 0;
    private static int failed = 0;

    private PumpingTests() {
    }

    // ---------- tiny assertion helpers ----------

    private static void check(String test, boolean condition, String detail) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL  " + test + ": " + detail);
        }
    }

    private static void eq(String test, Object expected, Object actual) {
        check(test, expected.equals(actual), "expected <" + expected + "> but got <" + actual + ">");
    }

    private static void isTrue(String test, boolean actual, String detail) {
        check(test, actual, detail + " was false");
    }

    private static void isFalse(String test, boolean actual, String detail) {
        check(test, !actual, detail + " was true");
    }

    private static void throwsIllegalArgument(String test, Runnable body, String detail) {
        try {
            body.run();
            check(test, false, detail + " did not throw");
        } catch (IllegalArgumentException e) {
            passed++;
        }
    }

    private static void report(String name) {
        System.out.println("  " + name);
    }

    // ---------- Role 1: Language and membership ----------

    private static void testMembers() {
        report("test_members");
        for (String s : new String[] {"", "01", "0011", "000111", "00001111"}) {
            isTrue("test_members", Language.isMember(s), "'" + s + "' in L");
        }
    }

    private static void testNonMembers() {
        report("test_non_members");
        for (String s : new String[] {"0", "1", "10", "001", "0111", "0101", "1100", "012"}) {
            isFalse("test_non_members", Language.isMember(s), "'" + s + "' in L");
        }
    }

    private static void testReasons() {
        report("test_reasons");
        isTrue("test_reasons", Language.check("10").reason().contains("P1"),
                "'10' blamed on P1");
        isTrue("test_reasons", Language.check("001").reason().contains("P2"),
                "'001' blamed on P2");
        isTrue("test_reasons", Language.check("012").reason().contains("outside"),
                "'012' blamed on the alphabet");
        isTrue("test_reasons", Language.check("0011").reason().contains("#0 = #1"),
                "'0011' accepted with counts");
    }

    private static void testMakeAndShortForm() {
        report("test_make_and_short");
        eq("test_make_and_short", "", Language.make(0));
        eq("test_make_and_short", "01", Language.make(1));
        eq("test_make_and_short", "000111", Language.make(3));
        eq("test_make_and_short", "0^3 1^3", Language.shortForm("000111"));
        eq("test_make_and_short", "eps", Language.shortForm(""));
        eq("test_make_and_short", "0^2 1^1 0^1", Language.shortForm("0010"));
        throwsIllegalArgument("test_make_and_short", () -> Language.make(-1), "make(-1)");
    }

    // ---------- Role 2: Setup and witness ----------

    private static void testWitness() {
        report("test_witness");
        for (int p = 1; p <= 7; p++) {
            Setup.Witness s = Setup.chooseWitness(p);
            eq("test_witness", Language.make(p), s.w());
            isTrue("test_witness", s.inLanguage(), "w in L for p = " + p);
            isTrue("test_witness", s.longEnough(), "|w| >= p for p = " + p);
            eq("test_witness", 2 * p, s.w().length());
        }
    }

    private static void testBadP() {
        report("test_bad_p");
        throwsIllegalArgument("test_bad_p", () -> Setup.chooseWitness(0), "chooseWitness(0)");
        throwsIllegalArgument("test_bad_p", () -> Setup.chooseWitness(-3), "chooseWitness(-3)");
    }

    // ---------- Role 3: Decomposition and pumping ----------

    private static void testAllSplitsLegalAndCounted() {
        report("test_all_splits_legal_and_counted");
        for (int p = 1; p <= 8; p++) {
            String w = Language.make(p);
            List<Split> splits = Decomposition.allSplits(w, p);
            eq("test_all_splits_legal_and_counted", Decomposition.countSplits(p), splits.size());
            for (Split s : splits) {
                isTrue("test_all_splits_legal_and_counted", s.valid(p),
                        "split legal for p = " + p);
                eq("test_all_splits_legal_and_counted", w, s.x() + s.y() + s.z());
                isTrue("test_all_splits_legal_and_counted",
                        s.yContents().contains("only 0s"), "y is all 0s for p = " + p);
            }
        }
    }

    private static void testPump() {
        report("test_pump");
        // w = 000111, |x| = 1, |y| = 2  ->  x = 0, y = 00, z = 111
        Split s = Decomposition.splitFromLengths(Language.make(3), 1, 2);
        eq("test_pump", "0", s.x());
        eq("test_pump", "00", s.y());
        eq("test_pump", "111", s.z());
        eq("test_pump", "0111", s.pump(0));          // pump down: 1 zero, 3 ones
        eq("test_pump", "000111", s.pump(1));        // j = 1 gives back w
        eq("test_pump", "00000111", s.pump(2));      // pump up: 5 zeros, 3 ones
        eq("test_pump", "0000000111", s.pump(3));    // 7 zeros, 3 ones
        throwsIllegalArgument("test_pump", () -> s.pump(-1), "pump(-1)");
    }

    private static void testIllegalSplitDetected() {
        report("test_illegal_split_detected");
        String w = Language.make(3);                       // 000111, p = 3
        isFalse("test_illegal_split_detected",
                Decomposition.splitFromLengths(w, 2, 2).valid(3), "|xy| = 4 > p legal");
        isFalse("test_illegal_split_detected",
                Decomposition.splitFromLengths(w, 0, 0).valid(3), "|y| = 0 legal");
        isTrue("test_illegal_split_detected",
                Decomposition.splitFromLengths(w, 2, 1).valid(3), "|x|=2 |y|=1 legal");
    }

    private static void testChooseJ() {
        report("test_choose_j");
        eq("test_choose_j", 2, Decomposition.chooseJ(null));
        eq("test_choose_j", 0, Decomposition.chooseJ(0));
        eq("test_choose_j", 5, Decomposition.chooseJ(5));
        throwsIllegalArgument("test_choose_j", () -> Decomposition.chooseJ(1), "chooseJ(1)");
        throwsIllegalArgument("test_choose_j", () -> Decomposition.chooseJ(-2), "chooseJ(-2)");
    }

    // ---------- Role 4: Contradiction and validation ----------

    private static void testEverySplitViolates() {
        report("test_every_split_violates");
        for (int p = 1; p <= 9; p++) {
            String w = Language.make(p);
            for (int j : new int[] {0, 2, 3}) {
                List<CaseResult> results = Contradiction.validateAll(w, p, j);
                eq("test_every_split_violates", Decomposition.countSplits(p), results.size());
                for (CaseResult c : results) {
                    isTrue("test_every_split_violates", c.violates(),
                            "p = " + p + ", j = " + j + ", y = " + c.split().y()
                                    + " pumped to '" + c.pumped() + "' which stayed in L");
                    MembershipReport r = c.report();
                    isTrue("test_every_split_violates", r.ordered(),
                            "order (P1) preserved for p = " + p);
                    isFalse("test_every_split_violates", r.balanced(),
                            "counts (P2) balanced for p = " + p);
                }
                isTrue("test_every_split_violates", Contradiction.conclusion(true).contains("NOT regular"),
                        "conclusion states non-regularity");
            }
        }
    }

    private static void testJ1NeverViolates() {
        report("test_j1_never_violates");
        for (int p = 1; p <= 5; p++) {
            String w = Language.make(p);
            for (Split s : Decomposition.allSplits(w, p)) {
                eq("test_j1_never_violates", w, s.pump(1));
                isTrue("test_j1_never_violates", Language.isMember(s.pump(1)),
                        "xy^1z in L for p = " + p);
            }
        }
        isTrue("test_j1_never_violates", Contradiction.conclusion(false).contains("does not yield"),
                "conclusion reports no contradiction");
    }

    // ---------- runner ----------

    public static void main(String[] args) {
        System.out.println("Running tests for " + Language.NAME);
        testMembers();
        testNonMembers();
        testReasons();
        testMakeAndShortForm();
        testWitness();
        testBadP();
        testAllSplitsLegalAndCounted();
        testPump();
        testIllegalSplitDetected();
        testChooseJ();
        testEverySplitViolates();
        testJ1NeverViolates();

        System.out.println();
        System.out.println("12 test methods, " + (passed + failed) + " assertions: "
                + passed + " passed, " + failed + " failed");
        if (failed == 0) {
            System.out.println("OK");
        } else {
            System.out.println("FAILED");
        }
        System.exit(failed == 0 ? 0 : 1);
    }
}
