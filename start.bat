@echo off
chcp 65001 >nul

set "PROJECT_DIR=%~dp0"
set "MVN=%PROJECT_DIR%maven\bin\mvn.cmd"

echo ========================================
echo   运输管理系统 - 一键部署启动
echo ========================================
echo.

:: 检查 Maven
if not exist "%MVN%" (
    echo [错误] 未找到 Maven
    echo.
    echo 请按以下步骤操作:
    echo   1. 下载 Maven: https://maven.apache.org/download.cgi
    echo      下载 apache-maven-3.9.9-bin.zip
    echo   2. 解压到当前目录下，文件夹名改为 maven
    echo      最终路径: %PROJECT_DIR%maven\bin\mvn.cmd
    echo   3. 重新运行本脚本
    echo.
    pause
    exit /b 1
)

:: ===== 构建前端 =====
echo [1/3] 构建前端 ...
cd /d "%PROJECT_DIR%frontend"
if not exist node_modules (
    call npm install
    if errorlevel 1 (
        echo 前端依赖安装失败!
        pause
        exit /b 1
    )
)
call npm run build
if errorlevel 1 (
    echo 前端构建失败!
    pause
    exit /b 1
)
echo 前端构建完成
echo.

:: ===== 构建后端 =====
echo [2/3] 构建后端 ...
cd /d "%PROJECT_DIR%backend"
call "%MVN%" clean package -DskipTests -q
if errorlevel 1 (
    echo 后端构建失败!
    pause
    exit /b 1
)
echo 后端构建完成
echo.

:: ===== 启动 =====
echo [3/3] 启动服务 ...
echo.
echo   访问地址: http://localhost:8080
echo   H2控制台: http://localhost:8080/h2-console
echo.
echo   按 Ctrl+C 停止服务
echo.
echo ========================================
echo.

cd /d "%PROJECT_DIR%backend"
java -jar target\zhtransport-1.0.0.jar
