# ====== STAGE 1: Build (instalando sbt con Coursier) ======
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

RUN apt-get update && apt-get install -y curl zip gzip ca-certificates && rm -rf /var/lib/apt/lists/*

RUN curl -fL https://github.com/coursier/launchers/raw/master/cs-x86_64-pc-linux.gz -o /usr/local/bin/cs.gz \
 && gunzip /usr/local/bin/cs.gz \
 && chmod +x /usr/local/bin/cs \
 && printf "Y\n" | cs setup \
 && ln -sf /root/.local/share/coursier/bin/sbt /usr/local/bin/sbt

# Copiamos build y carpeta project (AQUÍ debe estar project/plugins.sbt con sbt-assembly)
COPY build.sbt ./
COPY project ./project

# (debug) Ver que sí existe el plugin
RUN ls -lah project && echo "---- plugins.sbt ----" && cat project/plugins.sbt || true

RUN sbt -v update

# Código fuente
COPY src ./src

# Ensamblar y mover el jar a una ruta conocida
RUN sbt -v clean assembly \
 && echo "== Listando target ==" && ls -R target || true \
 && JAR="$(find target -type f -name '*assembly*.jar' | head -n1)" \
 && echo "== Assembly JAR encontrado: $JAR ==" \
 && test -n "$JAR" \
 && cp "$JAR" /app/app.jar

# ====== STAGE 2: Runtime (ligero) ======
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Copiamos el jar desde una ruta fija
COPY --from=builder /app/app.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["/bin/sh","-c","java $JAVA_OPTS -jar /app/app.jar"]