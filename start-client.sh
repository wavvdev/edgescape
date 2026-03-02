#!/bin/bash
cd "$(dirname "$0")/client"
JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
echo "Starting EdgePK client..."
"$JAVA_HOME/bin/java" -jar build/libs/darkan-client-shaded.jar 127.0.0.1
