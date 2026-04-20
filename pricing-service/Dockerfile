FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY pricing-service/pom.xml pricing-service/pom.xml
COPY pricing-service/src pricing-service/src
RUN mvn -f pricing-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/pricing-service/target/*.jar /pricing-service.jar
ENTRYPOINT ["java","-jar","/pricing-service.jar"]
