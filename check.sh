#!/bin/bash
set -eu
mkdir -p build/check
grep -Fq '<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"' src/main/AndroidManifest.xml
javac -encoding UTF-8 -d build/check src/main/java/cap/finance/{BankProvider,Book,Classifier,Crypto,Plan,Template,ScheduleGuard}.java Checks.java
java -cp build/check cap.finance.Checks "$@"
