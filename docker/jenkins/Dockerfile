FROM jenkins/jenkins:lts

USER root

# Node.js 20 설치
RUN curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt install nodejs -y

USER jenkins