FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY driver-service/pom.xml driver-service/pom.xml
COPY driver-service/src driver-service/src
RUN mvn -f driver-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/driver-service/target/*.jar /driver-service.jar
ENTRYPOINT ["java","-jar","/driver-service.jar"]
