# ---- Base image -------------------------------------------------
FROM eclipse-temurin:21

# ---- Copy the fat-jar (built by Maven) --------------------------
COPY target/robot-world-0.0.2-jar-with-dependencies.jar /app/robot-worlds.jar

# ---- Working directory -------------------------------------------
WORKDIR /app

# ---- Expose the server port --------------------------------------
EXPOSE 5050

# ---- Default entrypoint (the jar is always the same) ------------
ENTRYPOINT ["java", "-jar", "robot-worlds.jar","-p","5050"]