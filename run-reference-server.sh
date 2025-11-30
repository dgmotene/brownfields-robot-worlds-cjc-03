#!/bin/bash
JAR="libs/reference-server-0.2.3.jar"
if [ ! -f "$JAR" ]; then
    echo "Error: Reference server JAR not found at $JAR"
    exit 1
fi
echo "Starting reference server..."
java -jar "$JAR" &
SERVER_PID=$!
echo $SERVER_PID > /tmp/reference-server.pid
sleep 2 