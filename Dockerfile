FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY certs/ /tmp/certs/
RUN set -e; \
    encontrou=0; \
    for cert in /tmp/certs/*.crt /tmp/certs/*.pem; do \
        if [ -f "$cert" ]; then \
            nome="$(basename "$cert")"; \
            cp "$cert" "/usr/local/share/ca-certificates/${nome%.*}.crt"; \
            keytool -importcert -noprompt -trustcacerts \
                -cacerts -storepass changeit \
                -alias "custom-ca-${nome%.*}" \
                -file "$cert"; \
            encontrou=1; \
        fi; \
    done; \
    if [ "$encontrou" -eq 1 ]; then update-ca-certificates; fi; \
    rm -rf /tmp/certs

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY certs/ /tmp/certs/
RUN set -e; \
    encontrou=0; \
    for cert in /tmp/certs/*.crt /tmp/certs/*.pem; do \
        if [ -f "$cert" ]; then \
            nome="$(basename "$cert")"; \
            cp "$cert" "/usr/local/share/ca-certificates/${nome%.*}.crt"; \
            keytool -importcert -noprompt -trustcacerts \
                -cacerts -storepass changeit \
                -alias "custom-ca-${nome%.*}" \
                -file "$cert"; \
            encontrou=1; \
        fi; \
    done; \
    if [ "$encontrou" -eq 1 ]; then update-ca-certificates; fi; \
    rm -rf /tmp/certs

RUN groupadd --system appgroup && useradd --system --gid appgroup appuser

COPY --from=builder /app/target/*.jar app.jar
RUN chown appuser:appgroup /app/app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS:--XX:MaxRAMPercentage=75.0} -Dserver.port=${PORT:-8080} -jar /app/app.jar"]