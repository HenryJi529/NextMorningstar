FROM docker:cli AS docker
FROM eclipse-temurin:8-jre

RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone
ENV TZ=Asia/Shanghai

COPY --from=docker /usr/local/bin/docker /usr/local/bin/docker

WORKDIR /app

COPY njcb-quest-backend/web.jar /app/springboot.jar

EXPOSE 8088

CMD ["java", "-Duser.timezone=Asia/Shanghai", "-jar", "springboot.jar"]