#!/usr/bin/env bash
set -euo pipefail
mkdir -p "$ANDROID_AVD_HOME"
printf 'no\n' | "$ANDROID_HOME/cmdline-tools/22.0/bin/avdmanager" create avd \
  --name security-test --package "system-images;android-$TEST_API;default;x86_64" --device pixel_2
grep -Fx "target=android-$TEST_API" "$ANDROID_AVD_HOME/security-test.ini"
python3 - <<'PYAVD'
import os
from pathlib import Path
path = Path(os.environ['ANDROID_AVD_HOME']) / 'security-test.avd/config.ini'
lines = [line for line in path.read_text().splitlines() if not line.startswith('disk.dataPartition.size=')]
path.write_text('\n'.join(lines + ['disk.dataPartition.size=2048M']) + '\n')
PYAVD
emulator -no-metrics -no-boot-anim -cores 2 -partition-size 2048 -avd security-test -no-window -no-audio -no-snapshot -gpu software \
  -camera-back none -camera-front none -memory 2048 > "$ANDROID_USER_HOME/emulator.log" 2>&1 &
emulator_pid=$!
preserve_and_stop() {
  timeout 10s adb pull /sdcard/Android/data/com.janeullah.textextractorfrommedia/files/synthetic-screenshots screenshots/ >/dev/null 2>&1 || true
  kill "$emulator_pid" 2>/dev/null || true
}
trap preserve_and_stop EXIT
adb start-server
for attempt in $(seq 1 150); do
  if test "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1; then break; fi
  kill -0 "$emulator_pid"
  sleep 2
done
test "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell input keyevent 82
adb shell wm dismiss-keyguard
adb logcat -v threadtime > "$ANDROID_USER_HOME/synthetic-logcat.log" 2>&1 &
adb install -t app/build/outputs/apk/debug/app-debug.apk
adb install -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
timeout 180s adb shell am instrument -w -r -e disableAnalytics true \
  com.janeullah.textextractorfrommedia.test/androidx.test.runner.AndroidJUnitRunner | tee "$ANDROID_USER_HOME/instrumentation.log"
# Android's shell command can return success even when an instrumented assertion fails.
grep -Eq 'OK \(4 tests\)' "$ANDROID_USER_HOME/instrumentation.log"
! grep -Eq 'FAILURES|INSTRUMENTATION_FAILED|shortMsg=' "$ANDROID_USER_HOME/instrumentation.log"
adb pull /sdcard/Android/data/com.janeullah.textextractorfrommedia/files/synthetic-screenshots screenshots/
test -f screenshots/synthetic-screenshots/recognition-synthetic.png
