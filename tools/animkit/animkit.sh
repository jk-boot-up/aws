#!/usr/bin/env bash
#
# animkit -- builds a project's narrated animation, docs/animation.html.
#
#   tools/animkit/animkit.sh build basics/iam     one or more projects
#   tools/animkit/animkit.sh check basics/iam     check the story file only, no voice
#   tools/animkit/animkit.sh build all            every project with a docs/animation.story
#
# The Python environment and the voice live outside the repository, in ~/.cache/videokit, and are set up on first use.
# Builds one project at a time.
#
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export VIDEOKIT_HOME="${VIDEOKIT_HOME:-$HOME/.cache/videokit}"
PY="$VIDEOKIT_HOME/venv/bin/python"
if [ ! -x "$PY" ]; then
    echo "animkit: setting up $VIDEOKIT_HOME (first run only)" >&2
    python3 -m venv "$VIDEOKIT_HOME/venv"
    "$PY" -m pip install -q --upgrade pip
    "$PY" -m pip install -q -r "$HERE/../voicekit/requirements.txt"
fi
PYTHONPATH="$HERE:$HERE/../voicekit" exec "$PY" -m animkit "$@"
