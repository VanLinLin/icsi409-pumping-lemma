package pumping;

import java.util.List;

import pumping.Contradiction.CaseResult;
import pumping.Decomposition.Split;

/* Tests for the four roles. No test framework, so this runs with just a JDK:
 *
 *     java -cp out pumping.PumpingTests
 */
public final class PumpingTests {

    private static int passed = 0;
    private static int failed = 0;

    private PumpingTests() {
    }

    private static void check(boolean condition, String detail) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + detail);
        }
    }

    private static void eq(Object expected, Object actual) {
        check(expected.equals(actual), "expected <" + expected + "> but got <" + actual + ">");
    }

    private static void rejects(Runnable body, String what) {
        try {
            body.run();
            check(false, what + " should have been rejected");
        } catch (IllegalArgumentException e) {
            passed++;
        }
    }

    // Role 1 - language and membership

    private static void testMembership() {
        System.out.println("  testMembership");
        for (String s : new String[] {"", "01", "0011", "000111"}) {
            check(Language.isMember(s), "'" + s + "' should be in L");
        }
        for (String s : new String[] {"0", "1", "10", "001", "0111", "0101", "012"}) {
            check(!Language.isMember(s), "'" + s + "' should not be in L");
        }
    }

    private static void testReasons() {
        System.out.println("  testReasons");
        check(Language.check("10").reason().contains("P1"), "'10' should fail P1");
        check(Language.check("001").reason().contains("P2"), "'001' should fail P2");
        check(Language.check("012").reason().contains("outside"), "'012' has a bad symbol");
    }

    private static void testMakeAndShortForm() {
        System.out.println("  testMakeAndShortForm");
        eq("", Language.make(0));
        eq("000111", Language.make(3));
        eq("0^3 1^3", Language.shortForm("000111"));
        eq("eps", Language.shortForm(""));
    }

    // Role 2 - setup and witness

    private static void testWitness() {
        System.out.println("  testWitness");
        for (int p = 1; p <= 5; p++) {
            Setup.Witness s = Setup.chooseWitness(p);
            eq(Language.make(p), s.w());
            check(s.inLanguage(), "w should be in L for p = " + p);
            check(s.longEnough(), "|w| should be >= p for p = " + p);
        }
        rejects(() -> Setup.chooseWitness(0), "p = 0");
    }

    // Role 3 - decomposition and pumping

    private static void testSplits() {
        System.out.println("  testSplits");
        for (int p = 1; p <= 5; p++) {
            String w = Language.make(p);
            List<Split> splits = Decomposition.allSplits(w, p);
            eq(Decomposition.countSplits(p), splits.size());
            for (Split s : splits) {
                check(s.valid(p), "split should be legal for p = " + p);
                eq(w, s.x() + s.y() + s.z());
                check(s.yContents().contains("only 0s"), "y should be all 0s for p = " + p);
            }
        }
        // |xy| = 4 > p = 3, so the lemma could never hand us this one
        check(!Decomposition.splitFromLengths(Language.make(3), 2, 2).valid(3),
                "|xy| > p should be illegal");
    }

    private static void testPumpAndJ() {
        System.out.println("  testPumpAndJ");
        // w = 000111, |x| = 1, |y| = 2  ->  x = 0, y = 00, z = 111
        Split s = Decomposition.splitFromLengths(Language.make(3), 1, 2);
        eq("0111", s.pump(0));
        eq("000111", s.pump(1));
        eq("00000111", s.pump(2));
        eq(2, Decomposition.chooseJ(null));
        eq(0, Decomposition.chooseJ(0));
        rejects(() -> Decomposition.chooseJ(1), "j = 1");
    }

    // Role 4 - contradiction

    private static void testEverySplitViolates() {
        System.out.println("  testEverySplitViolates");
        for (int p = 1; p <= 5; p++) {
            for (int j : new int[] {0, 2}) {
                for (CaseResult c : Contradiction.validateAll(Language.make(p), p, j)) {
                    check(c.violates(), "p = " + p + ", j = " + j + ", y = " + c.split().y()
                            + ": '" + c.pumped() + "' stayed in L");
                    // the order is never broken, only the counts
                    check(c.report().ordered(), "P1 should still hold for p = " + p);
                    check(!c.report().balanced(), "P2 should be broken for p = " + p);
                }
            }
        }
        check(Contradiction.conclusion(true).contains("NOT regular"),
                "conclusion should state non-regularity");
    }

    private static void testJ1NeverViolates() {
        System.out.println("  testJ1NeverViolates");
        for (int p = 1; p <= 4; p++) {
            String w = Language.make(p);
            for (Split s : Decomposition.allSplits(w, p)) {
                eq(w, s.pump(1));
                check(Language.isMember(s.pump(1)), "x y^1 z should stay in L for p = " + p);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Running tests for " + Language.NAME);
        testMembership();
        testReasons();
        testMakeAndShortForm();
        testWitness();
        testSplits();
        testPumpAndJ();
        testEverySplitViolates();
        testJ1NeverViolates();

        System.out.println();
        System.out.println("8 tests, " + (passed + failed) + " checks: "
                + passed + " passed, " + failed + " failed");
        System.out.println(failed == 0 ? "OK" : "FAILED");
    }
}
