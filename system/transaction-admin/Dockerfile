FROM eclipse-temurin:25-jre

WORKDIR /app

COPY build/libs/transaction-admin.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
