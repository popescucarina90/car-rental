# Car Rental

Aplicație pentru o companie de închirieri auto: clienți, flotă, rezervări, plăți și recenzii.

- **Back-end:** Spring Boot 3, MySQL
- **Interfață grafică:** Angular
- **Documentație API:** Swagger

Documentația completă a proiectului se află în folderul `docs`.

## Pornire

Este nevoie doar de [Docker Desktop](https://www.docker.com/products/docker-desktop).

```
docker compose up --build
```

Pe Windows se poate folosi și `start.bat`, iar pe Linux / macOS `./start.sh`.

După pornire se deschide în browser:

- **http://localhost:4200** – aplicația
- **http://localhost:8090** – documentația API (Swagger)

Oprire: `Ctrl+C`, apoi `docker compose down`.

## Teste

```
./mvnw test
```
