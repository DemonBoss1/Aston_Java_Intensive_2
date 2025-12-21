FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Выводим отладочную информацию
RUN echo "=== Начало сборки ===" && ls -la /

# Копируем ВСЮ папку и потом извлекаем JAR
COPY . /source
RUN echo "=== После копирования source ===" && \
    ls -la /source && \
    echo "=== Проверяем target ===" && \
    ls -la /source/target/ 2>/dev/null || echo "Target не найден" && \
    echo "=== Копируем JAR ===" && \
    cp /source/target/config-server-1.0.0.jar /app/app.jar && \
    echo "=== Проверяем app.jar ===" && \
    ls -la /app/

EXPOSE 8888

ENTRYPOINT ["java", "-jar", "app.jar"]