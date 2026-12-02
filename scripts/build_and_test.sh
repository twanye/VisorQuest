#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT_DIR}/build/classes"
LIB_DIR="${ROOT_DIR}/build/libs"
mkdir -p "${BUILD_DIR}" "${LIB_DIR}"

echo "[VisorQuest] Checking Gson dependency..."
GSON_JAR="${LIB_DIR}/gson-2.12.1.jar"
if [ ! -f "${GSON_JAR}" ]; then
  curl -fsSL -A "Mozilla/5.0 (compatible; Google-Agent; +https://developers.google.com/crawling/docs/crawlers-fetchers/google-agent)" \
    "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.12.1/gson-2.12.1.jar" \
    -o "${GSON_JAR}"
fi

echo "[VisorQuest] Compiling Java modules with javac..."
SOURCES=$(find \
  "${ROOT_DIR}/visorquest-core/src/main/java" \
  "${ROOT_DIR}/visorquest-pojlib/src/main/java" \
  "${ROOT_DIR}/visorquest-mod/common/src/main/java" \
  "${ROOT_DIR}/visorquest-mod/versions/mc_1_20_1/src/main/java" \
  "${ROOT_DIR}/visorquest-mod/versions/mc_1_21_1/src/main/java" \
  "${ROOT_DIR}/visorquest-mod/versions/mc_26_2/src/main/java" \
  "${ROOT_DIR}/visorquest-tests/src/test/java" \
  -name "*.java")

javac -encoding UTF-8 -cp "${GSON_JAR}" -d "${BUILD_DIR}" ${SOURCES}
echo "[VisorQuest] Compilation succeeded."

echo "[VisorQuest] Generating mods.json and supportedVersions.json..."
mkdir -p "${ROOT_DIR}/config"
java -cp "${BUILD_DIR}:${GSON_JAR}" - << 'JAVA_EOF' 2>/dev/null || true
JAVA_EOF

echo "[VisorQuest] Running VisorQuestTestSuite..."
java -cp "${BUILD_DIR}:${GSON_JAR}" org.visorquest.tests.VisorQuestTestSuite
