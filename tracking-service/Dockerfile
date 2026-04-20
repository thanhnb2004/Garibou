FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY tracking-service/pom.xml tracking-service/pom.xml
COPY tracking-service/src tracking-service/src
RUN mvn -f tracking-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/tracking-service/target/*.jar /tracking-service.jar
ENTRYPOINT ["java","-jar","/tracking-service.jar"]
