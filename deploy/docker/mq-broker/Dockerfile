FROM openjdk:17-jdk
ENV TZ=Asia/Shanghai
MAINTAINER docker_maven docker_maven@email.com
WORKDIR /ROOT
ADD mq-broker-1.0-SNAPSHOT.jar mq-broker.jar
CMD ["java", "-version"]
ENTRYPOINT ["java", "-Dfile.encoding=utf-8", "-Xms128m", "-Xmx1024m", "-jar", "mq-broker.jar"]
EXPOSE 19000