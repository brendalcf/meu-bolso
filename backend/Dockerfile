FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN chmod +x mvnw && \
    ./mvnw -B package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system app && \
    useradd --system --gid app app

COPY --from=build /app/target/*.jar app.jar

USER app

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]
