@echo off
setlocal

set "SCRIPT_DIR=%~dp0"
set "TOOLS_SCRIPT=%SCRIPT_DIR%scripts\Install-ModToPrism.ps1"
set "INSTANCE_NAME=Ages Of Siege-0.1.0"

if not exist "%TOOLS_SCRIPT%" (
	echo Prism install helper was not found:
	echo %TOOLS_SCRIPT%
	exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%TOOLS_SCRIPT%" -JarDirectory "%SCRIPT_DIR%build\libs" -JarNamePattern "ages-of-siege-traders-*.jar" -InstanceName "%INSTANCE_NAME%"
exit /b %ERRORLEVEL%
