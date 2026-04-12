FROM eclipse-temurin:25-jdk
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} matching-service.jar
ENTRYPOINT ["java","-jar","/matching-service.jar"]
