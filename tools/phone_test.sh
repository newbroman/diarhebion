#!/bin/bash
# On an emulator: installs the old web-page app, moves it on three proverbs, updates it to the new build and checks that the
# place was kept; then plays, records and opens every screen. phone_test.sh <old.apk> <new.apk> <folder for pictures>
set -u
OLD=$1 NEW=$2 OUT=$3 P=uk.newbroman.diarhebion; mkdir -p "$OUT"; bad=0
screen() { adb shell uiautomator dump /sdcard/d.xml >/dev/null 2>&1; adb exec-out cat /sdcard/d.xml; }
has() { for _ in 1 2 3 4 5 6 7 8; do screen | grep -qF "$1" && { echo "ok: $1"; return 0; }; sleep 2; done; echo "MISSING: $1"; screen | grep -o ' text="[^"]\+"' | head -30; bad=1; return 1; }
tap() { local b; b=$(screen | python3 -c "
import re,sys
m=re.search(r'<node[^>]*(?:text|content-desc)=\"'+re.escape(sys.argv[1])+r'\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"',sys.stdin.read())
print(*(((int(m[1])+int(m[3]))//2,(int(m[2])+int(m[4]))//2) if m else ()))" "$1"); [ -n "$b" ] || { echo "NOTHING TO TAP: $1"; bad=1; return 1; }; adb shell input tap $b; sleep 1.5; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; }
adb install -r "$OLD" && adb shell am start -W -n $P/.MainActivity; sleep 12
has "1 of 63"; for i in 1 2 3; do tap Next; done; has "4 of 63"; shot 0-old; sleep 3
adb shell am force-stop $P; adb logcat -c
adb install -r "$NEW" && adb shell am start -W -n $P/.MainActivity; sleep 6
has "4 of 63" || { adb shell dumpsys activity exit-info $P | head -40; adb logcat -d -b all | grep -vE "nativeloader|dex2oat|CompatibilityChangeReporter" | grep -n -m1 -A400 "Displayed $P\|START u0.*$P" | grep -m1 -B250 "WIN DEATH" | cut -c1-230; adb logcat -d -b crash | head -60; }; shot 1-new
uid=$(adb shell dumpsys package $P | grep -oE -m1 '(appId|userId)=[0-9]+' | cut -d= -f2)
for s in Listen Slowly; do tap $s; heard=no; for _ in 1 2 3; do adb shell dumpsys audio | grep "u/pid:$uid/" | grep -q state:started && heard=yes; done
  echo "$s plays: $heard"; [ $heard = yes ] || { bad=1; adb shell dumpsys audio | grep "u/pid:$uid/" | cut -c1-200; }; sleep 4; done
adb shell pm grant $P android.permission.RECORD_AUDIO; tap "Record yourself"; shot 2-recording; has "Recording. Say the proverb"
sleep 2; tap "■  Stop"; sleep 1; shot 3-recorded; screen | grep -oE 'No voice was heard|Compare' | head -1
for s in "All proverbs:Search" "Back to the proverbs:Next"; do tap "${s%%:*}"; has "${s##*:}"; done
for s in Cards:Shuffle Quiz:Score Order:Check; do tap "${s%%:*}"; [ $s = Cards:Shuffle ] && has "I knew it" || has "${s##*:}"; shot "4-${s%%:*}"; done
adb shell cmd uimode night yes; sleep 2; shot 5-dark
adb shell am force-stop $P; adb shell am start -W -n $P/.MainActivity; sleep 4; has "4 of 63"
adb logcat -d | grep -E "FATAL|AndroidRuntime.*$P|MediaPlayer.*rror" | head -20
adb logcat -d | grep -q "FATAL EXCEPTION" && { echo CRASHED; adb logcat -d | grep -A25 "FATAL EXCEPTION" | head -40; bad=1; }
exit $bad
