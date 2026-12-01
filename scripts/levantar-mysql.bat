@echo off
REM Levanta el contenedor de MySQL del proyecto (Windows).
REM Ejecutar desde la carpeta raiz del proyecto:  scripts\levantar-mysql.bat

IF NOT EXIST .env (
  echo No existe el archivo .env. Copiando .env.example a .env (cambia las contrasenas).
  copy .env.example .env
)

docker compose up -d
echo Esperando a que MySQL arranque...
timeout /t 15 /nobreak >nul
docker compose ps
docker compose logs --tail=20 mysql
echo Listo. Conectate con DBeaver a 127.0.0.1:3308, base de datos: cinemex
