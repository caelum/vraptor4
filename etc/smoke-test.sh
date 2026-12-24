#!/bin/bash
# Starts both sample apps on Jetty and checks that their main pages work.
# Run "mvn install" on the root project first, and leave port 8080 free.
set -euo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
tmp=$(mktemp -d)
app=
pid=

stop() {
	if [ -n "$pid" ]; then
		kill "$pid" 2>/dev/null || true
		wait "$pid" 2>/dev/null || true
		pid=
	fi
}
trap 'stop; rm -rf "$tmp"' EXIT

fail() {
	echo "FAILED: $app: $1" >&2
	tail -n 60 "$tmp/server.log" >&2
	exit 1
}

start() {
	app=$1
	rm -f "$tmp/cookies"
	(cd "$root/$app" && exec mvn -B jetty:run) > "$tmp/server.log" 2>&1 &
	pid=$!
	for _ in $(seq 180); do
		if curl -s -o /dev/null http://localhost:8080/; then return; fi
		if ! kill -0 "$pid" 2>/dev/null; then break; fi
		sleep 1
	done
	fail "server did not start"
}

# expect <description> <text the page must contain> <curl arguments>
expect() {
	local what=$1 text=$2
	shift 2
	curl -sSL -b "$tmp/cookies" -c "$tmp/cookies" -o "$tmp/body" "$@" || fail "$what: request failed"
	grep -qF -- "$text" "$tmp/body" || { head -c 2000 "$tmp/body" >&2; fail "$what: '$text' not found"; }
	echo "ok: $app: $what"
}

start vraptor-blank-project
expect "index page with link" "It works!! VRaptor! /" http://localhost:8080/
stop

base=http://localhost:8080/vraptor-musicjungle
start vraptor-musicjungle
expect "login page with link" 'action="/vraptor-musicjungle/home/login"' "$base/"
expect "login" "vraptor-musicjungle/musics" -d login=vraptor -d password=vraptor "$base/home/login"
expect "add a song" "smoke-test-song" -F music.title=smoke-test-song -F "music.description=added by the smoke test" -F music.type=ROCK "$base/musics"
expect "list songs as json" '"title":"smoke-test-song"' "$base/musics/list/json"
expect "list songs as xml" "<title>smoke-test-song</title>" "$base/musics/list/xml"
stop
