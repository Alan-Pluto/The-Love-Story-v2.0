@echo off
chcp 65001 >nul
setlocal
set "NEED_PAUSE=1"
if not "%~1"=="" set "NEED_PAUSE="

REM The Love Story v2.0 前端一键发布双击入口
REM 作用：调用 scripts\deploy-frontends.ps1 构建并覆盖发布 frontend-site 与 frontend-admin。

set "ROOT_DIR=%~dp0"
set "PS_SCRIPT=%ROOT_DIR%scripts\deploy-frontends.ps1"

if not exist "%PS_SCRIPT%" (
    echo [ERROR] 未找到脚本: %PS_SCRIPT%
    echo 请确认当前 bat 位于项目根目录。
    echo.
    if defined NEED_PAUSE pause
    exit /b 1
)

echo [INFO] 开始执行前端发布流程...
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%PS_SCRIPT%" %*
set "EXIT_CODE=%ERRORLEVEL%"

echo.
if "%EXIT_CODE%"=="0" (
    echo [OK] 发布完成。
) else (
    echo [ERROR] 发布失败，退出码: %EXIT_CODE%
)
echo.
if defined NEED_PAUSE pause
exit /b %EXIT_CODE%
