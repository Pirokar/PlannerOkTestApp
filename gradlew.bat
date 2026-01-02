@echo off
setlocal
set DIR=%~dp0
set WRAPPER_JAR=%DIR%gradle\wrapper\gradle-wrapper.jar
set PROPS=%DIR%gradle\wrapper\gradle-wrapper.properties
if defined JAVA_HOME (
  set JAVA_CMD=%JAVA_HOME%\bin\java.exe
) else (
  set JAVA_CMD=java
)
%JAVA_CMD% -jar "%WRAPPER_JAR%" --properties "%PROPS%" %*
endlocal
