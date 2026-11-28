#!/bin/sh
#
# Gradle wrapper launcher.
# If gradle/wrapper/gradle-wrapper.jar is missing, it is downloaded once from the
# official Gradle repository and verified against the SHA-256 published by Gradle.
#
set -e
GRADLE_VERSION=8.9
APP_HOME=$(cd "$(dirname "$0")" && pwd -P)
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "gradle-wrapper.jar absent : téléchargement (Gradle $GRADLE_VERSION)…"
    TMP_JAR="$WRAPPER_JAR.tmp"
    curl -fsSL -o "$TMP_JAR" "https://raw.githubusercontent.com/gradle/gradle/v$GRADLE_VERSION.0/gradle/wrapper/gradle-wrapper.jar"
    EXPECTED=$(curl -fsSL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-wrapper.jar.sha256")
    if command -v sha256sum >/dev/null 2>&1; then
        ACTUAL=$(sha256sum "$TMP_JAR" | cut -d' ' -f1)
    else
        ACTUAL=$(shasum -a 256 "$TMP_JAR" | cut -d' ' -f1)
    fi
    if [ "$EXPECTED" != "$ACTUAL" ]; then
        rm -f "$TMP_JAR"
        echo "Somme SHA-256 de gradle-wrapper.jar invalide" >&2
        exit 1
    fi
    mv "$TMP_JAR" "$WRAPPER_JAR"
fi

if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD=java
fi

exec "$JAVACMD" -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew \
    -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
