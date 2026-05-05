FROM openjdk:17-jdk
ENV TZ=Asia/Shanghai
MAINTAINER docker_maven docker_maven@email.com
WORKDIR /ROOT
ADD mq-server-1.0-SNAPSHOT.jar mq-server.jar
CMD ["java", "-version"]
ENTRYPOINT ["java", "-Dfile.encoding=utf-8", "-Xms128m", "-Xmx1024m", "-jar", "mq-server.jar"]
EXPOSE 18000