FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Add the fat jar
ARG JAR=target/robot-world-0.0.2-jar-with-dependencies.jar
COPY ${JAR} /app/robot-world-0.0.2-jar

# Expose the required port INSIDE the container
EXPOSE 5050

ENTRYPOINT ["java", "-jar", "/app/robot-world-0.0.2-jar", "-p", "5050"]