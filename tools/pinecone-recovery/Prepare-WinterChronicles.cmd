@echo off
setlocal
set "WC_RECOVERY_DIR=%~dp0"
powershell.exe -NoProfile -Command "try { & ([ScriptBlock]::Create([IO.File]::ReadAllText((Join-Path $env:WC_RECOVERY_DIR 'prepare.ps1')))) $env:WC_RECOVERY_DIR } catch { [Console]::Error.WriteLine($_.Exception.Message); exit 1 }"
echo(
pause
