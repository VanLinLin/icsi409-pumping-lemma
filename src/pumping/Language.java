package pumping;

/* Student Role 1
 * L = { 0^n 1^n | n >= 0 }, using only the symbols 0 and 1.
 * All the 0s come before all the 1s.
 * There are as many 0s as 1s.
 * The empty string is in L.
 */
public final class Language {

    public static final char[] ALPHABET = {'0', '1'};
    public static final String NAME = "L = { 0^n 1^n | n >= 0 }";
    public static final String PROPERTY =
            "a string is in L when all 0s come before all 1s and there are as many 0s as 1s";

    private Language() {
    }

    // For one string, plus the reason.
    public record MembershipReport(String string, int zero, int one,
                                   boolean isAlphabet, boolean ordered, boolean balanced) {

        public boolean member() {
            return isAlphabet && ordered && balanced;
        }

        public String reason() {
            if (!isAlphabet) {
                return "contains a symbol outside {0, 1}";
            }
            if (!ordered) {
                return "a 1 appears before a 0, so it is not of the form 0...01...1 (P1 fails)";
            }
            if (!balanced) {
                return "#0 = " + zero + " but #1 = " + one + ", so the counts differ (P2 fails)";
            }
            return "0s before 1s and #0 = " + zero + ", #1 = " + one + ", so #0 = #1";
        }
    }

    // Check s against symbols.
    public static MembershipReport check(String s) {
        int z = count(s, '0');
        int on = count(s, '1');
        boolean isAlphabet = z + on == s.length();
        boolean order = !s.contains("10");   // no 1 is ever followed by a 0
        return new MembershipReport(s, z, on, isAlphabet, order, z == on);
    }

    // True if s is in L
    public static boolean isMember(String s) {
        return check(s).member();
    }

    // 0^n 1^n.
    public static String make(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be >= 0");
        }
        return "0".repeat(n) + "1".repeat(n);
    }

    // "000111" becomes "0^3 1^3".
    public static String shortForm(String s) {
        if (s.isEmpty()) {
            return "eps";
        }
        StringBuilder out = new StringBuilder();
        char r = s.charAt(0);
        int L = 0;
        for (char c : s.toCharArray()) {
            if (c == r) {
                L++;
            } else {
                out.append(r).append('^').append(L).append(' ');
                r = c;
                L = 1;
            }
        }
        out.append(r).append('^').append(L);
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
