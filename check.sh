#!/bin/bash
set -eu
mkdir -p build/check
javac -encoding UTF-8 -d build/check src/main/java/cap/finance/{BankProvider,Book,Crypto,Plan}.java Checks.java
java -cp build/check cap.finance.Checks "$@"
