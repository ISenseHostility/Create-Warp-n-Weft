#!/bin/sh
# Starts the real game with a small helper mod that builds a mill, clicks through every screen and takes screenshots.
#
#   tools/client_test/run.sh fabric-26.3
#
# It prints "ok" or "FAILED" for every check. The screenshots are in versions/<folder>/build/client_test/screenshots: look
# at them too. Needs xvfb and ffmpeg, but no screen. The helper is only added by client_test.gradle, so it never ends up
# in the jars.
set -eu
[ $# = 1 ] || { echo "Usage: $0 <folder in versions/>" >&2; exit 2; }
folder=$1
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
[ -f "$root/versions/$folder/gradle.properties" ] || { echo "There is no versions/$folder" >&2; exit 2; }

out=$root/versions/$folder/build/client_test
rm -rf "$out"
mkdir -p "$out/run" "$out/screenshots"
cat > "$out/run/options.txt" <<'OPTIONS'
onboardAccessibility:false
skipMultiplayerWarning:true
pauseOnLostFocus:false
tutorialStep:none
enableVsync:false
maxFps:120
guiScale:2
renderDistance:4
simulationDistance:5
soundCategory_master:0.0
narrator:0
bobView:false
OPTIONS

# SDL, which newer versions use, only finds the software renderer this way.
export SDL_VIDEO_FORCE_EGL=1
XDG_RUNTIME_DIR=$(mktemp -d)
export XDG_RUNTIME_DIR
export LIBGL_ALWAYS_SOFTWARE=1
trap 'rm -rf "$XDG_RUNTIME_DIR"' EXIT

cd "$root"
status=0
# A game that hangs has to stop at some point.
timeout "${CLIENT_TEST_LIMIT:-1500}" xvfb-run -a -s "-screen 0 1280x720x24" \
	./gradlew -I "$here/client_test.gradle" ":$folder:runClientTest" --max-workers=2 --console=plain \
	> "$out/game.log" 2>&1 || status=$?
sed -n 's/.*CLIENT TEST: //p' "$out/game.log"
if [ $status != 0 ] || ! grep -q 'CLIENT TEST: all checks passed' "$out/game.log"; then
	echo "$folder FAILED. See $out/game.log" >&2
	exit 1
fi
echo "$folder passed. Look at the pictures in $out/screenshots"
