#!/bin/bash
set -e
cd "$(dirname "$0")"
java -jar lib/jflex-full-1.9.1.jar -q nexus.flex
java -cp lib/java-cup-11b.jar java_cup.Main -parser Parser -symbols sym nexus.cup 2>&1 | grep -iE "conflict|error|warning" || true
javac -encoding UTF-8 -cp lib/java-cup-11b-runtime.jar -d build *.java
[ $# -eq 0 ] && set -- testes/*.nx
for f in "$@"; do
    java -cp build:lib/java-cup-11b-runtime.jar Main "$f"
    echo
done
