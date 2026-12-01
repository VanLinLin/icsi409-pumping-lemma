# Student 1 — Language & Membership

**Aditya Nayak** (`ad1tya512`) — Role 1, file `src/pumping/Language.java`.

## Language

L = { 0^n 1^n | n ≥ 0 }, using only the symbols 0 and 1.

## Is a string in L?

A string is in L when all three hold:

- Every symbol is 0 or 1. Anything else (`012`) is out immediately.
- All the 0s come before all the 1s. No 1 is ever followed by a 0.
- There are as many 0s as 1s.

The empty string is in L (n = 0).

## What Language.java has

- `check(s)` runs the three tests and gives a report: the counts, which test failed, and
  `reason()`, a sentence saying why.
- `isMember(s)` just says true or false. It is `check(s).member()`.
- `make(n)` builds 0^n 1^n. Setup uses it to make the witness.
- `shortForm(s)` prints `000111` as `0^3 1^3`, and the empty string as `eps`.
- `NAME`, `ALPHABET`, and `PROPERTY` store the language info.

## Test

Compile from the folder that contains `src/`:

```
javac -d out src/pumping/*.java test/pumping/*.java
```

(`build.sh` on Linux/macOS, `build.bat` on Windows, do the same thing and then run
`PumpingTests`. They do not run the tests below, so run those yourself.)

Then run:

```
java -cp out pumping.LanguageTests
```

26 checks, all passing. The test checks strings that should and should not be in L, checks
that `make(n)` is in L for n = 0..9, and checks the reason `check(s)` gives for each of the
three ways a string can fail.
