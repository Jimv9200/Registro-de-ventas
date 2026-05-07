FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY mvnw mvnw.cmd ./
COPY .mvn/ .mvn/
COPY pom.xml .

RUN ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:25-jre

WORKDIR /app

RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
