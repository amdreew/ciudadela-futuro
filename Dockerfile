# ====== STAGE 1: Build (fat JAR con sbt-assembly) ======
FROM sbtscala/sbt:1.11.6-java21 AS builder
WORKDIR /app

# Copiamos solo lo necesario para cachear dependencias primero
COPY build.sbt ./
COPY project ./project
RUN sbt -v update

# Ahora el código fuente
COPY src ./src

# Ensamblar JAR "fat"
RUN sbt -v clean assembly

# ====== STAGE 2: Runtime (ligero) ======
FROM eclipse-temurin:21-jre
WORKDIR /app

# Ajustes de JVM (cámbialos si necesitas)
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Para Scala 3 el jar queda bajo target/scala-3/
COPY --from=builder /app/target/scala-3/*assembly*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["/bin/sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
