FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY wm-common/pom.xml wm-common/pom.xml
COPY wm-domain/pom.xml wm-domain/pom.xml
COPY wm-ports/pom.xml wm-ports/pom.xml
COPY wm-application/pom.xml wm-application/pom.xml
COPY wm-adapter-postgres/pom.xml wm-adapter-postgres/pom.xml
COPY wm-adapter-zerodha/pom.xml wm-adapter-zerodha/pom.xml
COPY wm-adapter-rest/pom.xml wm-adapter-rest/pom.xml
COPY wm-adapter-excel/pom.xml wm-adapter-excel/pom.xml
COPY wm-bootstrap/pom.xml wm-bootstrap/pom.xml
RUN ./mvnw -B dependency:go-offline

COPY . .
RUN ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/wm-bootstrap/target/wealth-manager.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
