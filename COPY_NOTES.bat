@echo off
echo ========================================
echo  Computer Anudeshak App - Notes Copy
echo ========================================
echo.
echo Notes copy ho rahi hain assets folder mein...

set SOURCE=D:\Computer anudeshak notes
set DEST=C:\Users\MSI\StudioProjects\ComputerAnudeshakApp\app\src\main\assets

REM Main index aur support files
copy /Y "%SOURCE%\index.html" "%DEST%\index.html"
copy /Y "%SOURCE%\about.html" "%DEST%\about.html"
copy /Y "%SOURCE%\contact.html" "%DEST%\contact.html"
copy /Y "%SOURCE%\privacy.html" "%DEST%\privacy.html"

REM Computer notes
xcopy /E /Y /I "%SOURCE%\Computer\*.*" "%DEST%\Computer\"

REM GK notes
xcopy /E /Y /I "%SOURCE%\GK\*.*" "%DEST%\GK\"

echo.
echo Saari notes copy ho gayi!
echo Android Studio mein Run karo.
echo.
pause
