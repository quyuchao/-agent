@echo off
set "JAVA_HOME=D:\java ruanjian\jdk-21.0.2"
echo JAVA_HOME=%JAVA_HOME%
call mvnw.cmd spring-boot:run -DskipTests
pause
