#!/bin/bash
# shotf.sh serial out : screencap to device file then pull (with timeouts)
export PATH=/home/box/android-sdk/platform-tools:$PATH
timeout 150 adb -s "$1" shell screencap -p /sdcard/s.png && timeout 60 adb -s "$1" pull /sdcard/s.png "$2" >/dev/null && ls -l "$2"
