#!/usr/bin/env bash
# publish.sh <token>: names the finished HTML and puts it on builds-1.12.2, in parts under GitHub's file limit.
set -euo pipefail
name="Eaglercraft-Online-1.12.2-$(tr -d ' \n\r' < VERSION).html"
out=$(mktemp -d)
ls -la wasm_gc_teavm/javascript_dist wasm_gc_teavm/javascript
html=$(ls wasm_gc_teavm/javascript_dist/*Download.html | head -1)
python3 eaglercraftonline/inject.py "$html" "$(tr -d ' \n\r' < VERSION) build ${GITHUB_RUN_NUMBER} (${GITHUB_SHA::7})"
cp "$html" "$out/$name"
cd "$out"
sha256sum "$name" > "$name.sha256"
if [ "$(stat -c %s "$name")" -gt 95000000 ]; then
  split -b 90m -d "$name" "$name.part"; rm "$name"; sha256sum "$name".part* > parts.sha256
  echo "Join the parts: cat $name.part* > $name && sha256sum -c $name.sha256" > README.md
fi
echo "$name" > latest.txt
echo "$GITHUB_SHA $GITHUB_RUN_NUMBER" > build.txt
ls -la
git init -q -b builds-1.12.2
git config user.name "github-actions[bot]"; git config user.email "github-actions[bot]@users.noreply.github.com"
git add -A; git commit -qm "Build $GITHUB_RUN_NUMBER of ${GITHUB_SHA::7}"
git push -q -f "https://x-access-token:$1@github.com/${GITHUB_REPOSITORY}.git" builds-1.12.2
