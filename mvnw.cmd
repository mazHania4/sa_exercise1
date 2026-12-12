@echo off
rem Maven Wrapper minimo para Windows: descarga Maven y lo ejecuta.
setlocal
set "BASE_DIR=%~dp0"
for /f "usebackq tokens=1,* delims==" %%a in ("%BASE_DIR%.mvn\wrapper\maven-wrapper.properties") do (
  if "%%a"=="distributionUrl" set "DIST_URL=%%b"
)
set "DIST_URL=%DIST_URL:.tar.gz=.zip%"
for %%f in ("%DIST_URL%") do set "ZIP_NAME=%%~nxf"
set "NAME=%ZIP_NAME:-bin.zip=%"
set "DIST_DIR=%USERPROFILE%\.m2\wrapper\dists\%NAME%"
set "MVN=%DIST_DIR%\%NAME%\bin\mvn.cmd"
if not exist "%MVN%" (
  echo Descargando %NAME% ...
  mkdir "%DIST_DIR%" 2>nul
  powershell -NoProfile -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%DIST_DIR%\%ZIP_NAME%'; Expand-Archive -Force '%DIST_DIR%\%ZIP_NAME%' '%DIST_DIR%'"
)
call "%MVN%" %*
endlocal
