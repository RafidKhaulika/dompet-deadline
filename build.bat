@echo off
rem Membangun Dompet Deadline tanpa Maven atau Gradle.
rem Pemakaian: build.bat [bangun^|test^|jalan]
setlocal
cd /d "%~dp0"

set SQLITE=lib\sqlite-jdbc-3.36.0.3.jar
set JUNIT=lib\junit-platform-console-standalone-1.10.2.jar

if "%1"=="" goto bangun
if "%1"=="bangun" goto bangun
if "%1"=="test" goto uji
if "%1"=="jalan" goto jalan
echo Perintah tidak dikenal: %1
echo Pakai: build.bat [bangun^|test^|jalan]
exit /b 1

:bangun
if not exist "%SQLITE%" goto tanpa_sqlite
call :kompilasi
if errorlevel 1 exit /b 1
rem Gabungkan driver SQLite ke dalam JAR supaya bisa berjalan sendiri.
mkdir build\jar
pushd build\jar
jar xf ..\..\%SQLITE%
popd
if exist build\jar\META-INF\MANIFEST.MF del build\jar\META-INF\MANIFEST.MF
xcopy /e /i /y /q build\classes build\jar >nul
> build\manifest.txt echo Main-Class: Main
if not exist dist mkdir dist
jar cfm dist\DompetDeadline.jar build\manifest.txt -C build\jar .
if errorlevel 1 exit /b 1
echo.
echo Selesai. JAR ada di dist\DompetDeadline.jar
echo Jalankan dengan: java -jar dist\DompetDeadline.jar
exit /b 0

:uji
if not exist "%JUNIT%" goto tanpa_junit
call :kompilasi
if errorlevel 1 exit /b 1
mkdir build\test-classes
javac --release 11 -encoding UTF-8 -cp "build\classes;%JUNIT%" -d build\test-classes test\service\*.java
if errorlevel 1 exit /b 1
java -jar "%JUNIT%" --class-path "build\classes;build\test-classes" --scan-class-path
exit /b %errorlevel%

:jalan
if not exist "%SQLITE%" goto tanpa_sqlite
call :kompilasi
if errorlevel 1 exit /b 1
java -cp "build\classes;%SQLITE%" Main
exit /b %errorlevel%

:kompilasi
if exist build rmdir /s /q build
mkdir build\classes
javac --release 11 -encoding UTF-8 -d build\classes src\*.java src\model\*.java src\repository\*.java src\service\*.java src\view\*.java
exit /b %errorlevel%

:tanpa_sqlite
echo Berkas %SQLITE% belum ada. Unduh dulu, caranya ada di lib\README.md.
exit /b 1

:tanpa_junit
echo Berkas %JUNIT% belum ada. Unduh dulu, caranya ada di lib\README.md.
exit /b 1
