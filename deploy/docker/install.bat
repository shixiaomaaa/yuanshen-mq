@echo off
set SOURCE_REPO=%USERPROFILE%\.m2\repository\com

:: 复制文件夹（/E 包含子目录，/I 如果目标是目录则创建，/Y 覆盖确认）
xcopy "yuanshen" "%SOURCE_REPO%\yuanshen\" /E /I /Y

:: 如果需要删除原文件夹，取消下面这行的注释
:: rmdir "yuanshen" /S /Q

echo 复制完成！
