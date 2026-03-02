#!/bin/bash
cd "$(dirname "$0")/server"
export JAVA_HOME="$(dirname "$0")/.jdk/jdk-19.0.2+7/Contents/Home"
echo "Starting EdgePK server on port 43595..."
./gradlew run
