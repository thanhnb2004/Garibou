FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY matching-service/pom.xml matching-service/pom.xml
COPY matching-service/src matching-service/src
RUN mvn -f matching-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/matching-service/target/*.jar /matching-service.jar
ENTRYPOINT ["java","-jar","/matching-service.jar"]
