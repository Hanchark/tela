#!/bin/bash
# usage: shot.sh <serial> <outfile>  — retries screencap until a non-empty PNG comes back
export PATH=/home/box/android-sdk/platform-tools:$PATH
for i in $(seq 1 10); do
  adb -s "$1" exec-out screencap -p > "$2" 2>/dev/null
  [ -s "$2" ] && exit 0
  sleep 3
done
exit 1
