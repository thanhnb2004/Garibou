FROM eclipse-temurin:25-jdk AS build
RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY user-service/src user-service/src
RUN mvn -f user-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
COPY --from=build /workspace/user-service/target/*.jar /user-service.jar
ENTRYPOINT ["java","-jar","/user-service.jar"]
