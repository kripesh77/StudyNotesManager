#!/bin/sh
# Gradle wrapper script for StudyShelf (official Gradle wrapper jar).
APP_HOME=$(cd "$(dirname "$0")" && pwd)
exec java -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" "$@"
