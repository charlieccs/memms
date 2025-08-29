FROM frolvlad/alpine-java:jdk8-slim

MAINTAINER [ASL] [casonhuang@ps.asl.com.hk]

RUN mkdir -p /var/log/java && \
    chmod 755 /var/log/java

ARG JAR_FILE=/target/*.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8080

# ENTRYPOINT ["java","-jar","/app.jar"]
ENTRYPOINT ["java", \
  "-XX:+PrintGCDetails", \
  "-XX:+PrintGCDateStamps", \
  "-XX:+PrintHeapAtGC", \
  "-XX:+UseGCLogFileRotation", \
  "-XX:NumberOfGCLogFiles=5", \
  "-XX:GCLogFileSize=20M", \
  "-Xloggc:/var/log/java/gc.log", \
  "-jar", "/app.jar"]