#!/usr/bin/env bash
# Compiles the plain-Kotlin code and runs its tests with the compiler and JUnit bundled with Gradle.
# A fallback for machines that cannot download dependencies. It does not replace ./gradlew test.
set -euo pipefail
cd "$(dirname "$0")/.."
lib="${GRADLE_HOME:-/opt/gradle}/lib"
jar() { find "$lib" -name "$1" | head -1; }
stdlib=$(jar 'kotlin-stdlib-[0-9]*.jar')
junit=$(jar 'junit-4*.jar')
hamcrest=$(jar 'hamcrest-core-*.jar')
compiler=$(jar 'kotlin-compiler-embeddable-*.jar')
compiler_cp="$compiler:$stdlib:$(jar 'kotlin-script-runtime-*.jar'):$(jar 'trove4j-*.jar'):$(jar 'annotations-*.jar'):$(jar 'kotlinx-coroutines-core-jvm-*.jar')"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
prayer=core/prayer/src
pkg=java/com/poswal/noor/core/prayer
# PrayerCalculator needs the adhan2 library, so it and its test are left out.
mapfile -t sources < <(
  find core/model/src -name '*.kt'
  find "$prayer" -name '*.kt' ! -name 'PrayerCalculator*.kt'
)
java -cp "$compiler_cp" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -no-stdlib -no-reflect -Werror -classpath "$stdlib:$junit" -d "$out" "${sources[@]}"
mapfile -t tests < <(find "$out" -name '*Test.class' | sed "s|^$out/||; s|\.class$||; s|/|.|g" | sort)
java -cp "$out:$stdlib:$junit:$hamcrest" org.junit.runner.JUnitCore "${tests[@]}"
