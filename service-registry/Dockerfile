FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY service-registry/pom.xml service-registry/pom.xml
COPY service-registry/src service-registry/src
RUN mvn -f service-registry/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /workspace/service-registry/target/*.jar /service-registry.jar
ENTRYPOINT ["java","-jar","/service-registry.jar"]
