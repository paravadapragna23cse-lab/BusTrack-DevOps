FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/bustrack-1.0.0.jar /app/bustrack.jar
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8081
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/bustrack.jar"]
