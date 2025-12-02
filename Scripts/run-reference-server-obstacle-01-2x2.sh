#!/bin/bash
JAR="libs/reference-server-0.2.3.jar"
PORT=5050
SIZE=2
OBSTACLE="0,1"

if [ ! -f "$JAR" ]; then
    echo "Error: Reference server JAR not found at $JAR"
    exit 1
fi

echo "Starting reference server: With obstacle at $OBSTACLE, ${SIZE}x${SIZE} world..."
java -jar "$JAR" -p $PORT -s $SIZE -o $OBSTACLE &
SERVER_PID=$!
echo $SERVER_PID > /tmp/reference-server-obstacle-01-2x2.pid
sleep 2