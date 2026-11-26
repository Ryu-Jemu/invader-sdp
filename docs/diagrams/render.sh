#!/usr/bin/env bash
# docs/diagrams/src/*.dot 을 라이트·다크 SVG와 PNG로 렌더링한다.
# 필요: Graphviz(dot), OFL 폰트 Pretendard(설치만 하면 되고 저장소에는 넣지 않는다).
set -euo pipefail
cd "$(dirname "$0")"

render() { # $1=이름 $2=테마 $3..=토큰=값
  local name=$1 theme=$2; shift 2
  local src="src/$name.dot" tmp
  tmp=$(mktemp)
  cp "$src" "$tmp"
  for kv in "$@"; do
    sed -i.bak "s|@${kv%%=*}@|${kv#*=}|g" "$tmp"
  done
  dot -Tsvg "$tmp" -o "out/$name-$theme.svg"
  dot -Tpng -Gdpi=144 "$tmp" -o "out/$name-$theme.png"
  rm -f "$tmp" "$tmp.bak"
}

LIGHT=(BG=#ffffff FG=#1f2328 NODE=#f6f8fa BORDER=#d0d7de EDGE=#57606a MUTED=#57606a ACCENT=#0969da)
DARK=(BG=#0d1117 FG=#e6edf3 NODE=#161b22 BORDER=#30363d EDGE=#8b949e MUTED=#8b949e ACCENT=#4493f8)

mkdir -p out
for f in src/*.dot; do
  name=$(basename "$f" .dot)
  render "$name" light "${LIGHT[@]}"
  render "$name" dark "${DARK[@]}"
done
echo "rendered: $(ls out | wc -l | tr -d ' ') files"
