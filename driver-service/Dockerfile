FROM eclipse-temurin:25-jdk
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} driver-service.jar
ENTRYPOINT ["java","-jar","/driver-service.jar"]
