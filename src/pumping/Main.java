package pumping;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.TreeSet;

import pumping.Contradiction.CaseResult;
import pumping.Decomposition.Split;

/**
 * Integration: walk through the full Pumping Lemma proof, step by step.
 *
 * Usage:
 *     java -cp out pumping.Main                     # asks for p (j = 2)
 *     java -cp out pumping.Main --p 4               # non-interactive, j = 2
 *     java -cp out pumping.Main --p 3 --j 0         # pump down instead of up
 *     java -cp out pumping.Main --p 5 --x 1 --y 2   # also highlight one specific split
 *     java -cp out pumping.Main --p 6 --show-all    # print every split
 */
public final class Main {

    private static final String RULE = "-".repeat(72);

    private Main() {
    }

    private static void step(int n, String title) {
        System.out.println();
        System.out.println("Step " + n + ". " + title);
    }

    static boolean run(int p, int j, Integer xLen, Integer yLen, boolean showAll) {
        System.out.println(RULE);
        System.out.println("Pumping Lemma proof assistant   language: " + Language.NAME);
        System.out.println("Membership property: " + Language.PROPERTY);
        System.out.println(RULE);

        step(1, "Assumption");
        System.out.println("  " + Setup.ASSUMPTION);

        step(2, "Pumping length");
        System.out.println("  Let p = " + p + " be the pumping length given by the lemma.");

        step(3, "Witness string");
        Setup.Witness s = Setup.chooseWitness(p);
        System.out.println("  w = 0^p 1^p = " + Language.shortForm(s.w()) + " = " + s.w());
        System.out.println("  w in L?   " + s.inLanguage()
                + "  (" + Language.check(s.w()).reason() + ")");
        System.out.println("  |w| >= p? " + s.longEnough()
                + "  (|w| = " + s.w().length() + ", p = " + p + ")");
        System.out.println("  Why this w: " + Setup.JUSTIFICATION);

        step(4, "Decompositions w = xyz with |y| > 0 and |xy| <= p");
        List<Split> splits = Decomposition.allSplits(s.w(), p);
        System.out.println("  The lemma does not tell us the split, so we must handle all of them.");
        System.out.println("  Number of legal splits: " + splits.size()
                + "  (= p(p+1)/2 = " + Decomposition.countSplits(p) + ")");
        if (showAll || p <= 4) {
            for (Split sp : splits) {
                System.out.printf("    x = %-6s y = %-6s z = %s%n",
                        sp.x().isEmpty() ? "eps" : sp.x(), sp.y(), sp.z());
            }
        } else {
            System.out.println("    (list omitted for p > 4; use --show-all to print every split)");
        }

        step(5, "What y can contain");
        TreeSet<String> kinds = new TreeSet<>();
        for (Split sp : splits) {
            String desc = sp.yContents();
            kinds.add(desc.substring(desc.indexOf('(') + 1, desc.length() - 1));
        }
        System.out.println("  Over all " + splits.size() + " splits, y is always: "
                + String.join(", ", kinds));
        System.out.println("  Reason: |xy| <= p and the first p symbols of w are all 0s, "
                + "so y = 0^k with 1 <= k <= p.");

        step(6, "Pumping value");
        System.out.println("  Choose j = " + j + "  ("
                + (j > 1 ? "pump up: add copies of y" : "pump down: delete y") + ")");

        step(7, "Pumped string");
        System.out.println("  General form: " + Decomposition.PUMPED_FORM);
        if (xLen != null && yLen != null) {
            Split chosen = Decomposition.splitFromLengths(s.w(), xLen, yLen);
            if (!chosen.valid(p)) {
                System.out.println("  Requested split |x| = " + xLen + ", |y| = " + yLen
                        + " is NOT legal (need |y| > 0 and |xy| <= " + p
                        + "); the lemma would never give it.");
            } else {
                CaseResult c = Contradiction.analyse(chosen, j);
                System.out.println("  Highlighted split: x = "
                        + (chosen.x().isEmpty() ? "eps" : chosen.x())
                        + ", y = " + chosen.y() + ", z = " + chosen.z());
                System.out.println("  x y^" + j + " z = " + c.pumped()
                        + "  = " + Language.shortForm(c.pumped()));
                System.out.println("  -> in L? " + c.report().member() + ": "
                        + Contradiction.explain(c, p));
            }
        }

        step(8, "Why the pumped string is not in L");
        List<CaseResult> results = Contradiction.validateAll(s.w(), p, j);
        List<CaseResult> shown = (showAll || p <= 4) ? results : new ArrayList<>(results.subList(0, 3));
        for (CaseResult c : shown) {
            Split sp = c.split();
            System.out.printf("  x=%s, y=%s: x y^%d z = %-10s in L? %s  -> %s%n",
                    sp.x().isEmpty() ? "eps" : sp.x(), sp.y(), j,
                    Language.shortForm(c.pumped()), c.report().member(), c.report().reason());
        }
        if (shown.size() < results.size()) {
            System.out.println("  ... " + (results.size() - shown.size())
                    + " more splits checked, same outcome");
        }
        System.out.println("  Example: " + Contradiction.explain(results.get(0), p));
        System.out.println("  General argument: y = 0^k (k >= 1), so x y^j z has p + (j-1)k zeros "
                + "but p ones; for j != 1 these differ, so x y^j z is not in L.");
        int violated = 0;
        for (CaseResult c : results) {
            if (c.violates()) {
                violated++;
            }
        }
        System.out.println("  Validation: " + violated + " / " + results.size()
                + " legal splits leave L.");

        step(9, "Contradiction and conclusion");
        boolean ok = violated == results.size();
        System.out.println("  " + Contradiction.conclusion(ok));
        System.out.println(RULE);
        return ok;
    }

    private static void usage(String message) {
        System.err.println("error: " + message);
        System.err.println("usage: java -cp out pumping.Main [--p P] [--j J] [--x I] [--y K] [--show-all]");
        System.exit(2);
    }

    public static void main(String[] args) {
        Integer p = null;
        Integer j = null;
        Integer xLen = null;
        Integer yLen = null;
        boolean showAll = false;

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            switch (a) {
                case "--show-all" -> showAll = true;
                case "--p", "--j", "--x", "--y" -> {
                    if (i + 1 >= args.length) {
                        usage(a + " needs a value");
                    }
                    int v;
                    try {
                        v = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        usage(a + " needs an integer, got '" + args[i] + "'");
                        return;
                    }
                    switch (a) {
                        case "--p" -> p = v;
                        case "--j" -> j = v;
                        case "--x" -> xLen = v;
                        case "--y" -> yLen = v;
                        default -> { }
                    }
                }
                case "-h", "--help" -> {
                    System.out.println("usage: java -cp out pumping.Main [--p P] [--j J] "
                            + "[--x I] [--y K] [--show-all]");
                    return;
                }
                default -> usage("unknown option '" + a + "'");
            }
        }

        if (p == null) {
            System.out.print("Enter pumping length p (>= 1): ");
            try (Scanner in = new Scanner(System.in)) {
                p = Integer.parseInt(in.nextLine().trim());
            } catch (RuntimeException e) {
                usage("p must be an integer");
                return;
            }
        }
        if (p < 1) {
            usage("p must be >= 1");
        }
        int jValue = 2;
        try {
            jValue = Decomposition.chooseJ(j);
        } catch (IllegalArgumentException e) {
            usage(e.getMessage());
        }
        run(p, jValue, xLen, yLen, showAll);
    }
}
