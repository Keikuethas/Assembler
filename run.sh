#!/usr/bin/env sh
# Сборка проекта и запуск CLI УВМ.
# Пример: ./run.sh assembler --input examples/negate-vector.csv --output build/negate.bin
set -e

ROOT=$(cd "$(dirname "$0")" && pwd)

"$ROOT/gradlew" --quiet installDist
exec "$ROOT/build/install/Assembler/bin/Assembler" "$@"
