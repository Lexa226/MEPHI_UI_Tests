#!/usr/bin/env bash
set -euo pipefail

adb install -r wikipedia.apk
appium --address 127.0.0.1 --port 4723 --log-no-colors >appium.log 2>&1 &
server=$!
trap 'kill "$server" 2>/dev/null || true' EXIT

curl -fsS --retry 20 --retry-delay 1 --retry-connrefused http://127.0.0.1:4723/status
mvn -B -ntp clean test -Pmobile
