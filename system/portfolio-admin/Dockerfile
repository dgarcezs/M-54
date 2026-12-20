FROM eclipse-temurin:25-jre

WORKDIR /app

COPY build/libs/portfolio-admin.jar app.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
