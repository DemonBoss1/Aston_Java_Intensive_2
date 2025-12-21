FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Копируем весь проект
COPY . .

# Собираем ВЕСЬ проект из корня
RUN mvn clean package -DskipTests

# Копируем готовые JAR в отдельные образы
FROM eclipse-temurin:21-jre-alpine AS config-server
WORKDIR /app
COPY --from=builder /build/config-server/target/*.jar app.jar
EXPOSE 8888
CMD ["java", "-jar", "app.jar"]