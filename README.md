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
```

| Option | Meaning |
|---|---|
| `--p` | pumping length, integer ≥ 1 (prompted if omitted) |
| `--j` | pumping value, default 2; `j = 1` is rejected because it returns w unchanged |
| `--x`, `--y` | lengths of one specific split to highlight; an illegal split is reported as illegal |

All p(p+1)/2 legal splits are always listed and checked.

## Tests

```
java -cp out pumping.PumpingTests      # all four roles: 8 tests, 402 checks
java -cp out pumping.LanguageTests     # role 1 on its own: 26 checks
```

8 tests (402 checks, all passing): membership, failure reasons, witness for p = 1..5, split
enumeration and legality, pumping and the choice of j, a check that every legal split leaves L
for p = 1..5 and j ∈ {0, 2}, and a check that j = 1 never does. No test framework is needed.

`LanguageTests` covers role 1 separately: strings in and out of L, `make(n)` for n = 0..9,
and the reason `check(s)` gives for each of the three ways a string can fail.

## Sample runs (`runs/`)

| File | Command | What it shows |
|---|---|---|
| `run1_p3_j2.txt` | `--p 3` | all 6 splits listed and pumped up |
| `run2_p4_j0.txt` | `--p 4 --j 0` | pumping down: fewer 0s than 1s |
| `run3_p6_j2_split.txt` | `--p 6 --x 2 --y 3` | larger p (all 21 splits) plus one highlighted split |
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
| `test/pumping/LanguageTests.java` | 1 – extra tests for the language and membership |

Empty strings print as `eps` (for ε) so the output is readable on consoles without UTF-8.
