@echo off
chcp 65001 >nul

cd /d "%~dp0backend"

if not exist target\zhtransport-1.0.0.jar (
    echo 后端未构建，请先运行 start.bat
    pause
    exit /b 1
)

echo.
echo   访问地址: http://localhost:8080
echo   H2控制台: http://localhost:8080/h2-console
echo.
echo   按 Ctrl+C 停止服务
echo.
echo ========================================
echo.

java -jar target\zhtransport-1.0.0.jar
