FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=Asia/Hong_Kong
COPY --from=builder /build/target/ai-gateway-saas-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 18080
ENTRYPOINT ["java","-jar","/app/app.jar"]
