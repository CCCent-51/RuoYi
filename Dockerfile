# 若依项目 Dockerfile
# 用于容器化部署 Spring Boot 应用

FROM openjdk:8-jre-alpine

# 设置工作目录
WORKDIR /app

# 复制 jar 包
COPY ruoyi-admin/target/ruoyi-admin.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置时区
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
