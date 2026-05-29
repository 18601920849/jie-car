@echo off
setlocal

set "MAVEN_HOME=%~dp0.mvn\wrapper\apache-maven-3.9.9"

if exist "%MAVEN_HOME%\bin\mvn.cmd" (
    call "%MAVEN_HOME%\bin\mvn.cmd" %*
    goto :eof
)

echo 正在下载 Maven 3.9.9 ...
set "WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"
set "DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"

:: download wrapper jar
if not exist "%WRAPPER_JAR%" (
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%WRAPPER_URL%','%WRAPPER_JAR%')"
)

:: download and extract maven
if not exist "%MAVEN_HOME%" (
    set "ZIP_FILE=%~dp0.mvn\wrapper\maven.zip"
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%DOWNLOAD_URL%','%ZIP_FILE%')"
    powershell -Command "Expand-Archive -Path '%ZIP_FILE%' -DestinationPath '%~dp0.mvn\wrapper' -Force"
    del "%ZIP_FILE%" >nul 2>&1
)

if exist "%MAVEN_HOME%\bin\mvn.cmd" (
    call "%MAVEN_HOME%\bin\mvn.cmd" %*
) else (
    echo Maven 下载失败，请手动安装 Maven
    exit /b 1
)
