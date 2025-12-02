FROM maven:3.9.5-eclipse-temurin-17 AS builder 
WORKDIR /app 
COPY pom.xml .      
COPY .mvn/ .mvn     
COPY mvnw .     
RUN ./mvnw dependency:go-offline    
COPY src ./src      
RUN ./mvnw package -DskipTests      
FROM eclipse-temurin:17-jdk-focal   
WORKDIR /app 
COPY --from=builder /app/target/*.jar app.jar   
EXPOSE 8080 
ENTRYPOINT ["java", "-jar", "app.jar"] 