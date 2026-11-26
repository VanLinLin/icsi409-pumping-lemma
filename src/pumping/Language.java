package pumping;

/* Role 1 - Language and membership.
 *
 * L = { 0^n 1^n | n >= 0 }: some 0s followed by the same number of 1s.
 * A string is in L when (P1) every 0 comes before every 1, and (P2) #0 = #1.
 */
public final class Language {

    public static final String NAME = "L = { 0^n 1^n | n >= 0 }";
    public static final char[] ALPHABET = {'0', '1'};
    public static final String PROPERTY =
            "a string is in L exactly when (P1) all 0s come before all 1s and (P2) #0 = #1";

    private Language() {
    }

    /** The verdict for one string, plus the reason. */
    public record MembershipReport(String string, int zeros, int ones,
                                   boolean onlyAlphabet, boolean ordered, boolean balanced) {

        public boolean member() {
            return onlyAlphabet && ordered && balanced;
        }

        public String reason() {
            if (!onlyAlphabet) {
                return "contains a symbol outside {0, 1}";
            }
            if (!ordered) {
                return "a 1 appears before a 0, so it is not of the form 0...01...1 (P1 fails)";
            }
            if (!balanced) {
                return "#0 = " + zeros + " but #1 = " + ones + ", so the counts differ (P2 fails)";
            }
            return "0s before 1s and #0 = #1 = " + zeros;
        }
    }

    /** Check s against P1 and P2. */
    public static MembershipReport check(String s) {
        boolean onlyAlphabet = true;
        for (char c : s.toCharArray()) {
            if (c != '0' && c != '1') {
                onlyAlphabet = false;
                break;
            }
        }
        boolean ordered = !s.contains("10");   // no 1 is ever followed by a 0
        int zeros = count(s, '0');
        int ones = count(s, '1');
        return new MembershipReport(s, zeros, ones, onlyAlphabet, ordered, zeros == ones);
    }

    public static boolean isMember(String s) {
        return check(s).member();
    }

    /** 0^n 1^n. */
    public static String make(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be >= 0");
        }
        return "0".repeat(n) + "1".repeat(n);
    }

    /** "000111" -> "0^3 1^3". */
    public static String shortForm(String s) {
        if (s.isEmpty()) {
            return "eps";
        }
        StringBuilder out = new StringBuilder();
        char runChar = s.charAt(0);
        int runLen = 0;
        for (char c : s.toCharArray()) {
            if (c == runChar) {
                runLen++;
            } else {
                out.append(runChar).append('^').append(runLen).append(' ');
                runChar = c;
                runLen = 1;
            }
        }
        out.append(runChar).append('^').append(runLen);
        return out.toString();
    }

    private static int count(String s, char target) {
        int n = 0;
        for (char c : s.toCharArray()) {
            if (c == target) {
                n++;
            }
        }
        return n;
    }
}
