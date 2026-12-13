@echo off
setlocal

REM Prefer the JDK 25 bundled with the user's OneClient installation when present.
set "OC_JDK=%APPDATA%\Polyfrost\OneClient\metadata\java\microsoft-jdk-25.0.5.1-windows-x64\jdk-25.0.5.1+2"
if exist "%OC_JDK%\bin\java.exe" (
  set "JAVA_HOME=%OC_JDK%"
  set "PATH=%JAVA_HOME%\bin;%PATH%"
)

where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install JDK 25 or set JAVA_HOME.
  exit /b 1
)

java -version
call gradlew.bat --no-daemon clean build
if errorlevel 1 (
  echo.
  echo Build failed. Please send the complete output above.
  exit /b 1
)

echo.
echo Build complete. Look in build\libs for the remapped, non-dev JAR.
endlocal
