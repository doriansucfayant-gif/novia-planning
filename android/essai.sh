#!/usr/bin/env bash
# Pose le widget dans un téléphone simulé et le photographie quatre fois : les images doivent être différentes.
set -euo pipefail
mkdir -p essai
adb shell settings put global hide_error_dialogs 1   # le lanceur du simulateur, lent, affiche sinon une alerte par-dessus
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb shell appwidget grantbind --package fr.novia.app
adb shell am start -W -n fr.novia.app/.Essai
sleep 45
for i in 1 2 3 4; do adb exec-out screencap -p > essai/widget-$i.png; sleep 1; done
adb shell dumpsys meminfo fr.novia.app > essai/memoire.txt
adb shell input tap 540 700; sleep 25; adb exec-out screencap -p > essai/ouvert.png
adb logcat -d | grep -iE "Archipel|AndroidRuntime" > essai/journal.txt || true
[ "$(md5sum essai/widget-*.png | cut -d' ' -f1 | sort -u | wc -l)" -ge 3 ]
