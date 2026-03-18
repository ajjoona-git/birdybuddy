@echo off
setlocal

set "JAVA21_HOME="

if defined JAVA_HOME_21_X64 set "JAVA21_HOME=%JAVA_HOME_21_X64%"
if not defined JAVA21_HOME if defined JDK21_HOME set "JAVA21_HOME=%JDK21_HOME%"

if not defined JAVA21_HOME (
    for /f "delims=" %%I in ('dir /b /ad "C:\Program Files\Eclipse Adoptium\jdk-21*" 2^>nul ^| sort /r') do (
        set "JAVA21_HOME=C:\Program Files\Eclipse Adoptium\%%I"
        goto runWithJava21
    )
)

:runWithJava21
if not defined JAVA21_HOME (
    echo JDK 21 not found. Set JAVA_HOME_21_X64 or JDK21_HOME first.
    exit /b 1
)

if not exist "%JAVA21_HOME%\bin\java.exe" (
    echo Invalid JDK 21 path: %JAVA21_HOME%
    exit /b 1
)

set "JAVA_HOME=%JAVA21_HOME%"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Using JAVA_HOME=%JAVA_HOME%
call "%~dp0gradlew.bat" %*
exit /b %ERRORLEVEL%
