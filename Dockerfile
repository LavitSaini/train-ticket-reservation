FROM maven:3.9.13-eclipse-temurin-8-noble AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM tomcat:9.0.124-jre8-temurin-noble
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/TrainBook.war /usr/local/tomcat/webapps/ROOT.war
ENV JAVA_OPTS="-Xms64m -Xmx256m"
EXPOSE 8080
CMD ["catalina.sh", "run"]
