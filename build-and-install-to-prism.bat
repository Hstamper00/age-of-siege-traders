@echo off
setlocal

set "LOCAL_JDK=C:\Users\harry\Documents\New project\tasks-mod\.tools\jdk17"
if exist "%LOCAL_JDK%\bin\java.exe" (
	set "JAVA_HOME=%LOCAL_JDK%"
	set "PATH=%JAVA_HOME%\bin;%PATH%"
)

call "%~dp0gradlew.bat" build
if errorlevel 1 exit /b %ERRORLEVEL%

call "%~dp0install-to-prism.bat"
exit /b %ERRORLEVEL%
