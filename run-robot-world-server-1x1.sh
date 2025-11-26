#!/bin/bash
cd target || { echo "Target directory not found"; exit 1; }
JAR=$(ls robot-world-0.0.2-jar-with-dependencies.jar 2>/dev/null | head -n 1)

if [ -z "$JAR" ]; then
    echo "Error: No JAR file found in target/"
    exit 1
fi

if lsof -i:5050 >/dev/null; then
    echo "Killing existing process on port $PORT"
    fuser -k 5050/tcp
fi
echo "Starting RobotWorldServer: 1x1 world..."
java -jar "$JAR" -p 5050 -s 1 &
SERVER_PID=$!
echo $SERVER_PID > /tmp/robot-world-server-1x1.pid
sleep 2 # Adjust as needed for server startup
cd ..