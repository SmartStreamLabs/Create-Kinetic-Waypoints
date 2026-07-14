@echo off
setlocal
set APP_HOME=%~dp0
if not defined GRADLE_USER_HOME set GRADLE_USER_HOME=%APP_HOME%.gradle-home
call "%APP_HOME%gradle-distribution\gradle-8.8\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
