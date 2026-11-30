@echo off
rem Maven Wrapper simplificado para Windows: baixa o Maven automaticamente na primeira execucao.
rem Uso: mvnw spring-boot:run
setlocal
set "MVNW_DIR=%~dp0"
set "MAVEN_CMD="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -ExecutionPolicy Bypass -File "%MVNW_DIR%.mvn\wrapper\baixar-maven.ps1"`) do set "MAVEN_CMD=%%i"
if not defined MAVEN_CMD (
  echo Falha ao baixar/preparar o Maven. Verifique sua conexao com a internet.
  exit /b 1
)
cd /d "%MVNW_DIR%"
call "%MAVEN_CMD%" %*
exit /b %ERRORLEVEL%
