#!/usr/bin/env bash
# Alternative without Maven: set JAVAFX_HOME to an extracted JavaFX SDK (https://gluonhq.com/products/javafx/).
#   export JAVAFX_HOME=/path/to/javafx-sdk-21
set -e
cd "$(dirname "$0")"
: "${JAVAFX_HOME:?Set JAVAFX_HOME to your JavaFX SDK folder}"
rm -rf out && mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
javac -encoding UTF-8 --release 17 --module-path "$JAVAFX_HOME/lib" --add-modules javafx.controls -d out @out/sources.txt
cp -r src/main/resources/* out/
java --module-path "$JAVAFX_HOME/lib" --add-modules javafx.controls -cp out Main
