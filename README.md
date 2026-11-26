# ICSI 409 Mini Project — Pumping Lemma Proof Assistant

**Option 2, proof type A (nonregular language). Language: L = { 0^n 1^n | n ≥ 0 }.**
Written in **Java** (JDK 17 or newer; developed and tested on OpenJDK 21). No third-party
libraries and no build tool are required — `javac` and `java` are enough.

The program walks through the full Pumping Lemma argument that L is not regular:
assumption → pumping length p → witness w = 0^p 1^p → **every** legal split
w = xyz (|y| > 0, |xy| ≤ p) → what y can contain → pumping value j →
pumped string → why it is not in L → contradiction and conclusion.

## Build

From this folder (the one containing `src/`):

```
javac -d out src/pumping/*.java test/pumping/*.java
```

Shortcuts: `./build.sh` (Linux/macOS) or `build.bat` (Windows) compile and then run the tests.

## How to run

```
java -cp out pumping.Main                      # asks for p interactively, j = 2
java -cp out pumping.Main --p 4                # p = 4, j = 2
java -cp out pumping.Main --p 4 --j 0          # pump down (j = 0) instead of up
java -cp out pumping.Main --p 6 --x 2 --y 3    # also highlight the split |x| = 2, |y| = 3
java -cp out pumping.Main --p 6 --show-all     # print every split even when p > 4
```

| Option | Meaning |
|---|---|
| `--p` | pumping length, integer ≥ 1 (prompted if omitted) |
| `--j` | pumping value, default 2; `j = 1` is rejected because it returns w unchanged |
| `--x`, `--y` | lengths of one specific split to highlight; an illegal split is reported as illegal |
| `--show-all` | list all p(p+1)/2 splits in Steps 4 and 8 |

## Tests

```
java -cp out pumping.PumpingTests
```

12 test methods (2048 assertions, all passing): membership (members, non-members, reasons),
witness for p = 1..7, split enumeration and legality, pumping, j validation, and a check that
every legal split leaves L for p = 1..9 and j ∈ {0, 2, 3}. The suite needs no test framework;
it prints a summary and exits with status 0 on success, 1 on failure.

## Sample runs (`runs/`)

| File | Command | What it shows |
|---|---|---|
| `run1_p3_j2.txt` | `--p 3` | all 6 splits listed and pumped up |
| `run2_p4_j0.txt` | `--p 4 --j 0` | pumping down: fewer 0s than 1s |
| `run3_p6_j2_split.txt` | `--p 6 --x 2 --y 3` | larger p (21 splits) plus one highlighted split |
| `run4_p3_illegal_split.txt` | `--p 3 --x 2 --y 2` | a split with \|xy\| > p is rejected as illegal |

## Code layout (one class per project role)

| File | Role |
|---|---|
| `src/pumping/Language.java` | 1 – Language & membership: the language, membership check with reason |
| `src/pumping/Setup.java` | 2 – Pumping setup & witness: assumption, p, w = 0^p 1^p and its justification |
| `src/pumping/Decomposition.java` | 3 – Decomposition & pumping: all legal splits, contents of y, choice of j, pumped string |
| `src/pumping/Contradiction.java` | 4 – Contradiction & validation: checks every split, explanation, conclusion |
| `src/pumping/Main.java` | 4 – Integration: runs the nine proof steps in order |
| `test/pumping/PumpingTests.java` | tests for all four roles |

Empty strings print as `eps` (for ε) so the output is readable on consoles without UTF-8.
