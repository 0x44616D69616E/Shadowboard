#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d); trap 'rm -rf "$OUT"' EXIT
S=app/src/main/java/org/shadowboard/app
javac -d "$OUT" "$S/Chess.java" "$S/GameText.java" "$S/MatchConfig.java" "$S/MatchClock.java" "$S/Sam.java" "$S/Protocol.java" "$S/ConnectionState.java" "$S/PreparedSession.java" tests/Test.java tests/SamTest.java tests/ConnectionTest.java tests/MatchTest.java tests/PeerClockTest.java tests/PreparedSessionTest.java tests/PreflightTest.java
java -cp "$OUT" Test

java -cp "$OUT" SamTest

java -cp "$OUT" ConnectionTest

java -cp "$OUT" MatchTest

java -cp "$OUT" PeerClockTest

java -cp "$OUT" PreparedSessionTest

java -cp "$OUT" PreflightTest
