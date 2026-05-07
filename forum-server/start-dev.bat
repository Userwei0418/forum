@echo off
chcp 65001 >nul
echo ========================================
echo   加载 .env.dev 环境变量
echo ========================================

REM 检查 .env.dev 文件是否存在
if not exist .env.dev (
    echo [错误] .env.dev 文件不存在！
    pause
    exit /b 1
)

REM 逐行读取并设置环境变量（跳过注释和空行）
for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env.dev") do (
    if not "%%a"=="" (
        if not "%%b"=="" (
            echo 设置: %%a=%%b
            set "%%a=%%b"
        )
    )
)

echo.
echo ========================================
echo   启动 Spring Boot 应用
echo ========================================
echo.
echo 提示: 按 Ctrl+C 可停止应用
echo.

REM 启动应用（移除 call，直接运行保持窗口）
mvn spring-boot:run -Dspring-boot.run.profiles=dev

REM 无论成功失败都暂停
echo.
echo ========================================
if errorlevel 1 (
    echo [错误] 应用异常退出！
) else (
    echo [信息] 应用已停止
)
echo ========================================
pause