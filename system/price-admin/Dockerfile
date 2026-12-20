FROM eclipse-temurin:25-jre

WORKDIR /app

COPY build/libs/price-admin.jar app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]
