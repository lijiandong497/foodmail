# 微信云托管 Dockerfile
# 构建说明：https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/scene/build/speed.html

FROM maven:3.6.0-jdk-8-slim AS build

WORKDIR /app

COPY src /app/src
COPY settings.xml pom.xml /app/

RUN mvn -s /app/settings.xml -f /app/pom.xml clean package -DskipTests

FROM alpine:3.13

RUN sed -i 's/dl-cdn.alpinelinux.org/mirrors.tencent.com/g' /etc/apk/repositories \
    && apk add --update --no-cache openjdk8-jre-base ca-certificates tzdata \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo Asia/Shanghai > /etc/timezone \
    && rm -f /var/cache/apk/*

WORKDIR /app

COPY --from=build /app/target/springboot-wxcloudrun-1.0.jar /app/app.jar

RUN mkdir -p /app/uploads

ENV UPLOAD_DIR=/app/uploads

EXPOSE 80

CMD ["java", "-jar", "/app/app.jar"]
