@echo off
rem Сборка проекта и запуск CLI УВМ.
rem Пример: run.bat assembler --input examples\negate-vector.csv --output build\negate.bin
setlocal
set "ROOT=%~dp0"

call "%ROOT%gradlew.bat" --quiet installDist
if errorlevel 1 exit /b 1

call "%ROOT%build\install\Assembler\bin\Assembler.bat" %*
exit /b %errorlevel%
