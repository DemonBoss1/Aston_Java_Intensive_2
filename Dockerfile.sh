# 1. Остановить все контейнеры
docker compose down -v

# 2. Удалить старые образы
docker rmi -f $(docker images | grep "config-server" | awk '{print $3}') 2>/dev/null || true

# 3. Пересобрать JAR
cd config-server
mvn clean package
cd ..

# 4. Проверить JAR файл
cd config-server
echo "Содержимое target:"
ls -la target/
echo "Проверка JAR:"
java -jar target/config-server-*.jar --version 2>&1 || echo "JAR проверяется..."
cd ..

# 5. Собрать и запустить с подробными логами
docker compose build --no-cache --progress=plain config-server
docker compose up config-server