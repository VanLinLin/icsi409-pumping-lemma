package pumping;

/* Student 1 tests
 *     java -cp out pumping.LanguageTests
 *
 * Each case is a string whether it should or should not be in L = { 0^n 1^n | n >= 0 }
 */
public final class LanguageTests {

    private static int pass = 0;
    private static int fail = 0;

    private LanguageTests() {
    }

    private static void member(String s, boolean exp) {
        boolean a = Language.isMember(s);
        if (a == exp) {
            pass++;
        } else {
            fail++;
            System.out.println("Fail: '" + s + "' should be " + exp);
        }
    }

    /* check(s) also has to say why, so test the reason and not just true/false. */
    private static void reason(String s, String expected) {
        String a = Language.check(s).reason();
        if (a.contains(expected)) {
            pass++;
        } else {
            fail++;
            System.out.println("Fail: reason for '" + s + "' was \"" + a
                    + "\", expected it to mention \"" + expected + "\"");
        }
    }

    public static void main(String[] args) {
        System.out.println("Running Language tests for " + Language.NAME);

        // in L
        member("", true);          // empty string
        member("01", true);
        member("0011", true);
        member("000111", true);

        // not in L
        member("0", false);        // only a 0
        member("1", false);        // only a 1
        member("0001", false);     // more 0s
        member("0111", false);     // more 1s
        member("10", false);       // 1 before 0
        member("0101", false);     // same counts, wrong order
        member("001", false);      // odd length
        member("012", false);      // bad symbol

        // make(n) is always in L
        for (int n = 0; n <= 9; n++) {
            member(Language.make(n), true);
        }

        // the three ways a string can fail, and the reason given for each
        reason("012", "outside {0, 1}");                 // not over the alphabet
        reason("10", "P1 fails");                        // a 1 before a 0
        reason("0001", "#0 = 3 but #1 = 1");             // counts differ
        reason("0011", "#0 = 2, #1 = 2, so #0 = #1");    // in L, reason says why

        System.out.println(pass + " passed, " + fail + " failed");
        System.out.println(fail == 0 ? "OK" : "FAILED");
    }
}
