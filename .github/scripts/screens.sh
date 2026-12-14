#!/bin/bash
# Captures de l'app avec le carnet fictif (build debug). Les images sont écrites
# en base64 dans le journal, entre des marqueurs, pour relecture.
set -u
adb install -r build/outputs/apk/debug/CAP-debug.apk
mkdir -p shots
shot() {
  sleep "${2:-6}"
  adb exec-out screencap -p > "shots/$1.png"
  echo "=====SHOT $1"; base64 -w0 "shots/$1.png"; echo; echo "=====END $1"
}
launch() {
  adb shell am force-stop fr.cap.finance.duo
  adb shell am start -n fr.cap.finance.duo/cap.finance.Main --ez demo true --ei tab "$1" --ei theme "$2" --es open "${3:-none}" >/dev/null
}
launch 0 1; shot accueil-clair 12
adb shell input swipe 540 1900 540 700 400; shot accueil-clair-bas 3
launch 0 2; shot accueil-sombre 8
launch 1 1; shot operations-clair 8
adb shell input swipe 540 1900 540 600 400; shot operations-clair-bas 3
launch 2 1; shot budget-clair 8
adb shell input swipe 540 1900 540 500 400; shot budget-clair-bas 3
adb shell input swipe 540 1900 540 500 400; shot budget-clair-objectif 3
launch 1 2; shot operations-sombre 8
launch 1 1; adb shell input swipe 540 2000 540 200 300; sleep 1; adb shell input swipe 540 2000 540 200 300; sleep 1; adb shell input swipe 540 2000 540 200 300; shot operations-liste 3
launch 0 1 picker; shot categories 8
launch 0 1 operation; shot operation 8
launch 0 2 settings; shot reglages 8
