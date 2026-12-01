# miniWAF 镜像构建
# 使用方式: 在项目根目录执行 mvn package -DskipTests 后,于 docker/ 目录执行
#   docker build -t miniwaf:latest .
# (docker-compose.yml 已配置好构建上下文,通常直接 docker compose up -d 即可)
FROM eclipse-temurin:8-jre

WORKDIR /app

# 构建上下文为 docker/ 目录,jar 需先复制到 docker/ 下
COPY miniWaf-0.0.1-SNAPSHOT.jar app.jar

# 9191: 管理控制台/API;其余端口为 WAF 站点监听端口(按需在 compose 中映射)
EXPOSE 9191

ENTRYPOINT ["java", "-jar", "app.jar"]
