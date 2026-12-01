#!/bin/zsh
# 로컬 실행: .env 를 환경변수로 읽어서 Spring Boot(backend) 를 띄운다
cd "$(dirname "$0")"
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
set -a; source .env; set +a
mvn spring-boot:run
