FROM eclipse-temurin:25-jre

WORKDIR /app

COPY build/libs/holding-admin.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
