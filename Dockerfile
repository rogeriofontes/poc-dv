FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

COPY pom.xml .
COPY cert-shared/pom.xml cert-shared/pom.xml
COPY cert-employees/pom.xml cert-employees/pom.xml
COPY cert-squads/pom.xml cert-squads/pom.xml
COPY cert-certifications/pom.xml cert-certifications/pom.xml
COPY cert-study-plans/pom.xml cert-study-plans/pom.xml
COPY cert-vouchers/pom.xml cert-vouchers/pom.xml
COPY cert-app/pom.xml cert-app/pom.xml

RUN apk add --no-cache maven && \
    mvn dependency:go-offline -B -DskipTests

COPY cert-shared/src cert-shared/src
COPY cert-employees/src cert-employees/src
COPY cert-squads/src cert-squads/src
COPY cert-certifications/src cert-certifications/src
COPY cert-study-plans/src cert-study-plans/src
COPY cert-vouchers/src cert-vouchers/src
COPY cert-app/src cert-app/src

RUN mvn clean package -B -DskipTests -pl cert-app -am

FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY --from=build /app/cert-app/target/*.jar app.jar

RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
