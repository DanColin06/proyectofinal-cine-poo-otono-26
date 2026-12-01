#!/bin/sh
# Levanta el contenedor de MySQL del proyecto (macOS / Linux).
# Ejecutar desde la carpeta raíz del proyecto:  sh scripts/levantar-mysql.sh

if [ ! -f .env ]; then
  echo "No existe el archivo .env. Copiando .env.example -> .env (cambia las contraseñas)."
  cp .env.example .env
fi

docker compose up -d
echo "Esperando a que MySQL arranque..."
sleep 15
docker compose ps
docker compose logs --tail=20 mysql
echo "Listo. Conéctate con DBeaver a 127.0.0.1:3308, base de datos: cinemex"
