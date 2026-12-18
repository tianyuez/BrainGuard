@echo off
setlocal
if "%~1"=="" goto usage
if "%~2"=="" goto usage
if not defined GKD_STORE_PASSWORD (
  echo Please set GKD_STORE_PASSWORD and GKD_KEY_PASSWORD environment variables first.
  exit /b 1
)
if not defined GKD_KEY_PASSWORD (
  echo Please set GKD_STORE_PASSWORD and GKD_KEY_PASSWORD environment variables first.
  exit /b 1
)
set "HERE=%~dp0"
set "KS=%HERE%..\signing\brainguard-release.keystore"
if not exist "%KS%" (
  echo Keystore not found: %KS%
  exit /b 1
)
if not exist "%HERE%apksigner\apksigner.bat" (
  echo apksigner not found: %HERE%apksigner\apksigner.bat
  exit /b 1
)
"%HERE%apksigner\apksigner.bat" sign --ks "%KS%" --ks-pass env:GKD_STORE_PASSWORD --key-pass env:GKD_KEY_PASSWORD --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --out "%~2" "%~1"
if errorlevel 1 (
  echo Sign failed.
  exit /b 1
)
echo Signed: %~2
echo Verify: "%HERE%apksigner\apksigner.bat" verify "%~2"
exit /b 0

:usage
echo Usage: sign-apk.bat input.apk output.apk
echo Requires JAVA_HOME pointing to JDK 21 and env vars GKD_STORE_PASSWORD / GKD_KEY_PASSWORD.
exit /b 1
