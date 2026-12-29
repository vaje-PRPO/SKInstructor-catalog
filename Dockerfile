# ---- Stopnja 1: gradnja z Mavnom ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

COPY . .

# testi tečejo v CI (potrebujejo Docker), tu jih preskočimo
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl catalog-api -am package -DskipTests

# ---- Stopnja 2: izvajanje ----
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --no-create-home app

COPY --from=build --chown=app:app /build/catalog-api/target/quarkus-app/ /app/

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]