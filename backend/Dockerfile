# 1단계: 빌드
FROM eclipse-temurin:17-jdk-alpine AS build-stage

WORKDIR /app

# gradle wrapper 및 설정 파일 먼저 복사
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

RUN chmod +x ./gradlew

# 소스 복사
COPY src src

# 빌드 (테스트 + spotless 제외)
RUN ./gradlew build -x test -x spotlessCheck

# 2단계: 실행
FROM eclipse-temurin:17-jre-alpine

ENV TZ=Asia/Seoul

WORKDIR /app

COPY --from=build-stage /app/build/libs/fintech-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]