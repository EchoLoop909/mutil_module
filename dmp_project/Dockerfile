 FROM maven:3.8.6-jdk-11 as build
 WORKDIR /app
 COPY . .
 COPY config/applications.properties /app/src/main/resources/application.properties
 RUN mvn clean package

 FROM tomcat:8.5-jdk11-corretto
 WORKDIR /usr/local/tomcat/webapps/
 COPY --from=build /app/target/springboot.war ./ROOT.war
 ENV TZ=Asia/Ho_Chi_Minh
 RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

 EXPOSE 8080
 CMD ["catalina.sh", "run"]
 ENTRYPOINT ["catalina.sh", "run"]


#
#FROM tomcat:9.0.85-jdk11
#WORKDIR /usr/local/tomcat/webapps/
#COPY /target/springboot.war ./ROOT.war
#ENV TZ=Asia/Ho_Chi_Minh
#RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
#EXPOSE 8080
#CMD ["catalina.sh", "run"]
