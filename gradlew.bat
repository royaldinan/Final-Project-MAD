@echo off
setlocal
set GRADLE_VERSION=8.10.2
set GRADLE_HOME_BOOT=%USERPROFILE%\.gradle\euforia-bootstrap\gradle-%GRADLE_VERSION%
set GRADLE_ZIP=%USERPROFILE%\.gradle\euforia-bootstrap\gradle-%GRADLE_VERSION%-bin.zip
if exist "%GRADLE_HOME_BOOT%\bin\gradle.bat" goto run_gradle
if not exist "%USERPROFILE%\.gradle\euforia-bootstrap" mkdir "%USERPROFILE%\.gradle\euforia-bootstrap"
echo Downloading Gradle %GRADLE_VERSION% (first run only)...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%GRADLE_ZIP%'"
if errorlevel 1 exit /b 1
powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%USERPROFILE%\.gradle\euforia-bootstrap' -Force"
if errorlevel 1 exit /b 1
:run_gradle
call "%GRADLE_HOME_BOOT%\bin\gradle.bat" %*
endlocal
