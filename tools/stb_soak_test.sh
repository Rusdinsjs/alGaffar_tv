#!/usr/bin/env bash
# ==============================================================================
# JWS TV Masjid Al-Gaffar — 24–72h STB Soak Test & Memory/Crash Monitor
# Usage:
#   ./tools/stb_soak_test.sh                    # Monitor connected ADB STB every 300s (24h default)
#   ./tools/stb_soak_test.sh --install          # Install Release APK first, then monitor
#   ./tools/stb_soak_test.sh --interval 60 --hours 72 --device 192.168.1.50:5555
# ==============================================================================
set -euo pipefail

PKG="id.algaffar.jwstv"
ACTIVITY="id.algaffar.jwstv/.MainActivity"
APK_PATH="app/build/outputs/apk/release/alGaffar-tv-jws.apk"
INTERVAL_SEC=300
DURATION_HOURS=24
MAX_PSS_MB=180
DO_INSTALL=0
DEVICE_SERIAL=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --install) DO_INSTALL=1; shift ;;
    --apk) APK_PATH="$2"; shift 2 ;;
    --interval) INTERVAL_SEC="$2"; shift 2 ;;
    --hours) DURATION_HOURS="$2"; shift 2 ;;
    --max-pss-mb) MAX_PSS_MB="$2"; shift 2 ;;
    --device) DEVICE_SERIAL="$2"; shift 2 ;;
    *) echo "Unknown arg: $1"; exit 1 ;;
  esac
done

ADB_CMD=(adb)
if [[ -n "$DEVICE_SERIAL" ]]; then
  ADB_CMD=(adb -s "$DEVICE_SERIAL")
fi

echo "Checking ADB device connection..."
"${ADB_CMD[@]}" get-state >/dev/null

if [[ "$DO_INSTALL" -eq 1 ]]; then
  if [[ ! -f "$APK_PATH" ]]; then
    echo "ERROR: APK not found at $APK_PATH. Run ./gradlew assembleRelease first."
    exit 1
  fi
  echo "Installing Release APK: $APK_PATH"
  "${ADB_CMD[@]}" install -r -d "$APK_PATH"
fi

echo "Launching $ACTIVITY ..."
"${ADB_CMD[@]}" shell am start -W -n "$ACTIVITY" >/dev/null
"${ADB_CMD[@]}" logcat -c

STAMP="$(date +%Y%m%d_%H%M%S)"
REPORT_CSV="soak_report_${STAMP}.csv"
CRASH_LOG="soak_crashes_${STAMP}.log"
echo "timestamp,elapsed_min,pid,total_pss_mb,java_heap_mb,native_heap_mb,graphics_mb,status" > "$REPORT_CSV"

START_EPOCH="$(date +%s)"
END_EPOCH="$((START_EPOCH + DURATION_HOURS * 3600))"
PREV_PID=""
PEAK_PSS=0
RESTART_COUNT=0
ALERT_COUNT=0

echo "Soak test started. Target: ${DURATION_HOURS}h | Interval: ${INTERVAL_SEC}s | RAM Threshold: ${MAX_PSS_MB} MB"
echo "CSV Report : $REPORT_CSV"
echo "Crash Log  : $CRASH_LOG"

while [[ "$(date +%s)" -lt "$END_EPOCH" ]]; do
  NOW_ISO="$(date -Iseconds)"
  NOW_EPOCH="$(date +%s)"
  ELAPSED_MIN="$(((NOW_EPOCH - START_EPOCH) / 60))"

  PID="$("${ADB_CMD[@]}" shell pidof -s "$PKG" 2>/dev/null | tr -d '\r' || true)"
  if [[ -z "$PID" ]]; then
    STATUS="NOT_RUNNING"
    ALERT_COUNT=$((ALERT_COUNT + 1))
    echo "[$NOW_ISO] ALERT: $PKG is NOT running!" | tee -a "$CRASH_LOG"
    echo "$NOW_ISO,$ELAPSED_MIN,0,0,0,0,0,$STATUS" >> "$REPORT_CSV"
  else
    if [[ -n "$PREV_PID" && "$PID" != "$PREV_PID" ]]; then
      RESTART_COUNT=$((RESTART_COUNT + 1))
      echo "[$NOW_ISO] WARN: Process PID changed ($PREV_PID -> $PID) — possible crash/restart!" | tee -a "$CRASH_LOG"
    fi
    PREV_PID="$PID"

    MEMINFO="$("${ADB_CMD[@]}" shell dumpsys meminfo "$PKG" 2>/dev/null | tr -d '\r')"
    TOTAL_KB="$(echo "$MEMINFO" | awk '/TOTAL PSS:/ {print $3; exit} /^[[:space:]]*TOTAL:/ {print $2; exit}')"
    JAVA_KB="$(echo "$MEMINFO" | awk '/Java Heap:/ {print $3; exit}')"
    NATIVE_KB="$(echo "$MEMINFO" | awk '/Native Heap:/ {print $3; exit}')"
    GFX_KB="$(echo "$MEMINFO" | awk '/Graphics:/ {print $2; exit}')"

    TOTAL_MB="$(( ${TOTAL_KB:-0} / 1024 ))"
    JAVA_MB="$(( ${JAVA_KB:-0} / 1024 ))"
    NATIVE_MB="$(( ${NATIVE_KB:-0} / 1024 ))"
    GFX_MB="$(( ${GFX_KB:-0} / 1024 ))"

    if [[ "$TOTAL_MB" -gt "$PEAK_PSS" ]]; then
      PEAK_PSS="$TOTAL_MB"
    fi

    STATUS="OK"
    if [[ "$TOTAL_MB" -gt "$MAX_PSS_MB" ]]; then
      STATUS="HIGH_RAM"
      ALERT_COUNT=$((ALERT_COUNT + 1))
      echo "[$NOW_ISO] ALERT: TOTAL PSS ${TOTAL_MB} MB exceeded ${MAX_PSS_MB} MB!" | tee -a "$CRASH_LOG"
    fi

    echo "[$NOW_ISO] +${ELAPSED_MIN}m | PID=$PID | PSS=${TOTAL_MB}MB (Java=${JAVA_MB}MB Native=${NATIVE_MB}MB Gfx=${GFX_MB}MB) | $STATUS"
    echo "$NOW_ISO,$ELAPSED_MIN,$PID,$TOTAL_MB,$JAVA_MB,$NATIVE_MB,$GFX_MB,$STATUS" >> "$REPORT_CSV"
  fi

  # Check logcat for FATAL EXCEPTION or ANR since last sample
  FATAL_HITS="$("${ADB_CMD[@]}" logcat -d -b crash 2>/dev/null | grep -E "FATAL EXCEPTION|ANR in ${PKG}|${PKG}" || true)"
  if [[ -n "$FATAL_HITS" ]]; then
    ALERT_COUNT=$((ALERT_COUNT + 1))
    {
      echo "=== [$NOW_ISO] CRASH/ANR DETECTED ==="
      echo "$FATAL_HITS"
    } >> "$CRASH_LOG"
    "${ADB_CMD[@]}" logcat -c
  fi

  sleep "$INTERVAL_SEC"
done

echo "=============================================================================="
echo "Soak Test Completed (${DURATION_HOURS}h)"
echo "Peak TOTAL PSS : ${PEAK_PSS} MB (Limit: ${MAX_PSS_MB} MB)"
echo "PID Restarts   : ${RESTART_COUNT}"
echo "Total Alerts   : ${ALERT_COUNT}"
echo "Report saved   : ${REPORT_CSV}"
echo "=============================================================================="
