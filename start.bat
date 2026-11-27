@echo off
rem Builds and starts the GUI, the application and the MySQL database (only Docker is needed)
cd /d "%~dp0"
echo Starting Car Rental... the first start can take a few minutes.
echo When you see "Started CarRentalApplication", open http://localhost:4200 in the browser (API docs: http://localhost:8090)
docker compose up --build
pause
