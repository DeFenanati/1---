@echo off
chcp 65001 >nul
set "JAVA_HOME=C:\Program Files\Zulu\zulu-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MAVEN_PROJECTBASEDIR=e:\毕设\1\pet-platform-backend"
cd /d "e:\毕设\1\pet-platform-backend"
"%JAVA_HOME%\bin\java.exe" -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain spring-boot:run
