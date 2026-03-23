@echo off
echo ====================================================
echo   EduTrack Pro - Remplacement des fichiers view/
echo ====================================================

set WORKSPACE=C:\Users\Eva\workspace\CAHIER DE TEXTE\src\view
set SOURCE=%~dp0src\main\java\view

echo.
echo [1] Suppression des anciens fichiers...
del "%WORKSPACE%\DashboardChef.java" /f /q 2>nul
del "%WORKSPACE%\DashboardEnseignant.java" /f /q 2>nul
del "%WORKSPACE%\DashboardResponsable.java" /f /q 2>nul
echo     OK - Anciens fichiers supprimes

echo.
echo [2] Copie des nouveaux fichiers...
copy /Y "%SOURCE%\DashboardChef.java" "%WORKSPACE%\DashboardChef.java"
copy /Y "%SOURCE%\DashboardEnseignant.java" "%WORKSPACE%\DashboardEnseignant.java"
copy /Y "%SOURCE%\DashboardResponsable.java" "%WORKSPACE%\DashboardResponsable.java"
echo     OK - Nouveaux fichiers copies

echo.
echo [3] Suppression du cache Eclipse (bin/)...
set BIN=C:\Users\Eva\workspace\CAHIER DE TEXTE\bin\view
del "%BIN%\DashboardChef*.class" /f /q 2>nul
del "%BIN%\DashboardEnseignant*.class" /f /q 2>nul
del "%BIN%\DashboardResponsable*.class" /f /q 2>nul
echo     OK - Cache .class supprime

echo.
echo ====================================================
echo   TERMINE ! Maintenant dans Eclipse :
echo   1. Clic droit sur le projet
echo   2. Refresh (F5)
echo   3. Project ^> Clean...
echo   4. Run
echo ====================================================
pause
