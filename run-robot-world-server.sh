#!/bin/bash
cd target || { echo "Target directory not found"; exit 1; }
JAR=$(ls robot-world-0.0.2-jar-with-dependencies.jar 2>/dev/null | head -n 1)
if [ -z "$JAR" ]; then
    echo "Error: No JAR file found in target/"
    exit 1
fi
echo "Starting RobotWorldServer..."
java -jar "$JAR" &
SERVER_PID=$!
echo $SERVER_PID > /tmp/robot-world-server.pid
sleep 2 # Adjust as needed for server startup
cd ..