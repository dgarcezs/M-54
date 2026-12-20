FROM eclipse-temurin:25-jre

WORKDIR /app

COPY build/libs/ca-admin.jar app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]
