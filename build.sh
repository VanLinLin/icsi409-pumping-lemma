#!/bin/sh
# Compile everything into out/ and run the test suite.
set -e
javac -d out $(find src test -name '*.java')
java -cp out pumping.PumpingTests
