# ---- Base image -------------------------------------------------
FROM eclipse-temurin:11-jre-alpine

# ---- Copy the fat-jar (built by Maven) --------------------------
ADD target/robot-worlds-*-jar-with-dependencies.jar /app/robot-worlds.jar

# ---- Working directory -------------------------------------------
WORKDIR /app

# ---- Expose the server port --------------------------------------
EXPOSE 5050

# ---- Default entrypoint (the jar is always the same) ------------
ENTRYPOINT ["java", "-jar", "robot-worlds.jar"]