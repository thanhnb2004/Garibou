FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY config-server/pom.xml config-server/pom.xml
COPY config-server/src config-server/src
RUN mvn -f config-server/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /workspace/config-server/target/*.jar /config-server.jar
ENTRYPOINT ["java","-jar","/config-server.jar"]
