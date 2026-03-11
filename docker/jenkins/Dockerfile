FROM jenkins/jenkins:lts

USER root

# Java 17 설치
RUN apt-get update && apt-get install -y openjdk-17-jdk

# Node.js 20 설치
RUN curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt install nodejs -y

USER jenkins