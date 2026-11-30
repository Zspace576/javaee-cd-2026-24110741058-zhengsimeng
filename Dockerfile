# 多阶段构建：Maven 编译 WAR，再放入 Tomcat 9（javax.*）运行
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM tomcat:9.0-jdk11-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/target/Struts2Demo2.war /usr/local/tomcat/webapps/Struts2Demo2.war
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8"
EXPOSE 8080
CMD ["catalina.sh", "run"]
