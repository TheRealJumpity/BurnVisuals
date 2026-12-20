@echo off
setlocal
cd /d "%~dp0"

echo [BurnVisuals] Creating BurnVisuals-1.21.11-Project.zip ...

where python >nul 2>nul
if %errorlevel%==0 (
    python build_and_zip.py %*
    goto :done
)

where py >nul 2>nul
if %errorlevel%==0 (
    py -3 build_and_zip.py %*
    goto :done
)

echo [BurnVisuals] Python was not found. Install Python 3 from https://www.python.org/ and run this file again.
exit /b 1

:done
if %errorlevel% neq 0 (
    echo [BurnVisuals] Packaging failed.
    exit /b %errorlevel%
)
echo [BurnVisuals] Done.
endlocal
