@rem Gradle wrapper launcher (Windows).
@rem If gradle\wrapper\gradle-wrapper.jar is missing, run ./gradlew once (Git Bash/WSL) or `gradle wrapper --gradle-version 8.9`.
@echo off
set APP_HOME=%~dp0
set WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
if not exist "%WRAPPER_JAR%" (
  echo gradle-wrapper.jar absent : lancez "gradle wrapper --gradle-version 8.9" une fois.
  exit /b 1
)
if defined JAVA_HOME (set JAVACMD=%JAVA_HOME%\bin\java.exe) else (set JAVACMD=java.exe)
"%JAVACMD%" -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
