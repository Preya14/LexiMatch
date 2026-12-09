FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY . .
RUN mkdir -p build && javac -d build src/*.java
CMD ["java", "-cp", "build", "WebServer"]