package pumping;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import pumping.Contradiction.CaseResult;
import pumping.Decomposition.Split;

/* Integration: print the nine steps of the proof in order.
 *
 *     java -cp out pumping.Main                     asks for p, uses j = 2
 *     java -cp out pumping.Main --p 4               p = 4, pump up
 *     java -cp out pumping.Main --p 4 --j 0         pump down
 *     java -cp out pumping.Main --p 6 --x 2 --y 3   also look at one specific split
 */
public final class Main {

    private static final String RULE = "-".repeat(72);

    private Main() {
    }

    private static void step(int n, String title) {
        System.out.println();
        System.out.println("Step " + n + ". " + title);
    }

    static boolean run(int p, int j, Integer xLen, Integer yLen) {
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
        for (Split sp : splits) {
            System.out.printf("    x = %-6s y = %-6s z = %s%n",
                    sp.x().isEmpty() ? "eps" : sp.x(), sp.y(), sp.z());
        }

        step(5, "What y can contain");
        boolean allZeros = true;
        for (Split sp : splits) {
            if (!sp.yContents().contains("only 0s")) {
                allZeros = false;
            }
        }
        System.out.println("  Is y a block of 0s in all " + splits.size() + " splits? " + allZeros);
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
        int violated = 0;
        for (CaseResult c : results) {
            Split sp = c.split();
            System.out.printf("  x=%s, y=%s: x y^%d z = %-10s in L? %s  -> %s%n",
                    sp.x().isEmpty() ? "eps" : sp.x(), sp.y(), j,
                    Language.shortForm(c.pumped()), c.report().member(), c.report().reason());
            if (c.violates()) {
                violated++;
            }
        }
        System.out.println("  Example: " + Contradiction.explain(results.get(0), p));
        System.out.println("  General argument: y = 0^k (k >= 1), so x y^j z has p + (j-1)k zeros "
                + "but p ones; for j != 1 these differ, so x y^j z is not in L.");
        System.out.println("  Validation: " + violated + " / " + results.size()
                + " legal splits leave L.");

        step(9, "Contradiction and conclusion");
        boolean ok = violated == results.size();
        System.out.println("  " + Contradiction.conclusion(ok));
        System.out.println(RULE);
        return ok;
    }

    public static void main(String[] args) {
        Integer p = null;
        Integer j = null;
        Integer xLen = null;
        Integer yLen = null;

        try {
            for (int i = 0; i + 1 < args.length; i++) {
                if (args[i].equals("--p")) {
                    p = Integer.parseInt(args[i + 1]);
                } else if (args[i].equals("--j")) {
                    j = Integer.parseInt(args[i + 1]);
                } else if (args[i].equals("--x")) {
                    xLen = Integer.parseInt(args[i + 1]);
                } else if (args[i].equals("--y")) {
                    yLen = Integer.parseInt(args[i + 1]);
                }
            }

            if (p == null) {
                Scanner in = new Scanner(System.in);
                System.out.print("Enter pumping length p (>= 1): ");
                p = Integer.parseInt(in.nextLine().trim());
            }
            run(p, Decomposition.chooseJ(j), xLen, yLen);
        } catch (NumberFormatException e) {
            System.out.println("Input error: p, j, --x and --y must be whole numbers.");
        } catch (NoSuchElementException e) {
            System.out.println("Input error: no pumping length given. Pass it instead, e.g. --p 4.");
        } catch (IllegalArgumentException e) {
            System.out.println("Input error: " + e.getMessage());
        }
    }
}
