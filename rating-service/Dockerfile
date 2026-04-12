FROM eclipse-temurin:25-jdk
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} rating-service.jar
ENTRYPOINT ["java","-jar","/rating-service.jar"]
