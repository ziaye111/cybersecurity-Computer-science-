@echo off
cd /d "%~dp0"
if exist "C:\msys64\ucrt64\bin\python.exe" set "PATH=C:\msys64\ucrt64\bin;%PATH%"
if exist ".venv\bin\python.exe" (
  ".venv\bin\python.exe" manage.py runserver -6 [::1]:49721
) else if exist ".venv\Scripts\python.exe" (
  ".venv\Scripts\python.exe" manage.py runserver -6 [::1]:49721
) else (
  python manage.py runserver -6 [::1]:49721
)
if errorlevel 1 pause

