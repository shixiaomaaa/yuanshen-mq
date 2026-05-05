set logging.level.com.yuanshen.mq=info
@echo off
chcp 65001 > nul
echo 正在启动MQ Server...
start "MQ Server" cmd /c "chcp 65001 > nul && java -Dfile.encoding=UTF-8 -jar mq-server-1.0-SNAPSHOT.jar"

echo 等待Server端口就绪...
:CHECK_PORT
timeout /t 2 > nul
netstat -an | find ":18000" > nul
if errorlevel 1 (
    echo 端口18000尚未就绪，继续等待...
    goto CHECK_PORT
)

echo Server启动成功，正在启动MQ Broker...
start "MQ Broker" cmd /c "chcp 65001 > nul && java -Dfile.encoding=UTF-8 -jar mq-broker-1.0-SNAPSHOT.jar"

echo 两个服务已启动...

set SOURCE_REPO=%USERPROFILE%\.m2\repository\com

:: 复制文件夹（/E 包含子目录，/I 如果目标是目录则创建，/Y 覆盖确认）
xcopy "yuanshen" "%SOURCE_REPO%\yuanshen\" /E /I /Y

:: 如果需要删除原文件夹，取消下面这行的注释
:: rmdir "yuanshen" /S /Q

echo 复制完成！
