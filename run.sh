#!/usr/bin/env bash
# Starts the application with Maven (downloads JavaFX the first time). Needs JDK 17+ and Maven.
cd "$(dirname "$0")"
mvn -q javafx:run
