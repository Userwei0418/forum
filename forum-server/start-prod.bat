@echo off
chcp 65001 >nul
echo ========================================
echo   加载 .env.prod.local 环境变量
echo   【本地模拟生产环境】
echo ========================================

REM 检查文件是否存在
if not exist .env.prod.local (
    echo [错误] .env.prod.local 文件不存在！
    echo 请复制 .env.prod 并修改为本地配置
    pause
    exit /b 1
)

REM 加载环境变量
for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env.prod.local") do (
    if not "%%a"=="" (
        if not "%%b"=="" (
            echo 设置: %%a=%%b
            set "%%a=%%b"
        )
    )
)

echo.
echo ========================================
echo   启动 Spring Boot 应用 [PROD 模式]
echo ========================================
echo.
echo [警告] 当前为生产模式配置！
echo.

mvn spring-boot:run -Dspring-boot.run.profiles=prod

echo.
echo ========================================
if errorlevel 1 (
    echo [错误] 应用异常退出！
) else (
    echo [信息] 应用已停止
)
echo ========================================
pause