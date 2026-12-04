
# Build the Java WAR
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests
  
  # Run the WAR using Tomcat 11
FROM tomcat:11.0-jdk21-temurin

COPY --from=build /app/target/online-quiz-app.war \
    /usr/local/tomcat/webapps/ROOT.war

COPY start.sh /start.sh

RUN chmod +x /start.sh

EXPOSE 10000

CMD ["/start.sh"]
