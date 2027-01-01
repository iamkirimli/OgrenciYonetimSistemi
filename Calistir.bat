@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0" || exit /b 1
set "proje=%CD%"
where.exe java.exe >nul 2>&1
if errorlevel 1 goto javayok

rem JDK varsa guncel kaynaklari derle. Yalnizca Java varsa hazir JAR'i ac.
set "mod=jar"
where.exe javac.exe >nul 2>&1
if errorlevel 1 goto baslat
javac -encoding UTF-8 -cp . Main.java Ogrenci.java Ders.java OgrenciYonetimi.java DosyaIslemleri.java
if errorlevel 1 goto hata
set "mod=kaynak"

:baslat
if /i "%~1"=="sunum" (
    cd "Ornek" || goto hata
    echo Sunum modu - Ornek klasorundeki kayitlar kullaniliyor.
)
if "%mod%"=="kaynak" (
    java -cp "%proje%" Main
) else (
    java -jar "%proje%\OgrenciYonetimSistemi.jar"
)
if errorlevel 1 goto hata
popd
exit /b 0

:javayok
echo Java bulunamadi. JDK 17 veya daha yeni bir surum kurun.
goto bekle

:hata
echo Program baslatilirken veya calisirken hata olustu.
echo Yukaridaki mesaji ve Java surumunu kontrol edin.

:bekle
popd
pause
exit /b 1
