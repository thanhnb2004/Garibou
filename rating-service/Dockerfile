FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY rating-service/pom.xml rating-service/pom.xml
COPY rating-service/src rating-service/src
RUN mvn -f rating-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/rating-service/target/*.jar /rating-service.jar
ENTRYPOINT ["java","-jar","/rating-service.jar"]
