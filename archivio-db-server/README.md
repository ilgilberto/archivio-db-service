# archivio-db-server

Microservizio Spring Boot 4 / Java 21 pronto per essere eseguito in Docker dietro Traefik su:

`https://ilgilberto.it/api/archivio`

## Endpoint esposti

Base path applicativo:

`/api/archivio`

Endpoint REST:

- `GET /api/archivio/immagini`
- `GET /api/archivio/immagini/{id}`
- `GET /api/archivio/immagini/next-row`
- `POST /api/archivio/immagini`
- `PUT /api/archivio/immagini/{id}`
- `PUT /api/archivio/immagini/{id}/metadata`
- `DELETE /api/archivio/immagini/{id}`

## Modifiche introdotte

- rimosso il parent Maven esterno non presente nello zip
- reso il progetto buildabile in modo autonomo con `spring-boot-starter-parent`
- allineato il `context-path` a `/api/archivio`
- allineato il controller a `/immagini`
- aggiunti `Dockerfile`, `docker-compose.yml`, `.dockerignore`, `.env.example`
- predisposta l'integrazione con Traefik sulla rete Docker esterna `traefik_public`

## Build locale

```bash
mvn clean package
```

Jar prodotto:

```bash
target/archivio-db-server.jar
```

## Avvio locale senza Docker

Serve un PostgreSQL raggiungibile dalla URL configurata.

```bash
export ARCHIVIO_DB_URL=jdbc:postgresql://localhost:5432/archivio
export ARCHIVIO_DB_USERNAME=archivio
export ARCHIVIO_DB_PASSWORD=archivio
java -jar target/archivio-db-server.jar
```

## Avvio con Docker Compose

1. Copiare `.env.example` in `.env`
2. impostare una password reale in `.env`
3. avviare:

```bash
docker compose up -d --build
```

## Database

Lo schema viene creato da Flyway all'avvio tramite la migration:

- `src/main/resources/db/migration/V1__create_immagini.sql`

Hibernate è configurato in `validate`, quindi non crea le tabelle: valida solo che lo schema esista e sia coerente.

## Health check

Actuator è esposto sotto il context path applicativo:

```bash
GET /api/archivio/actuator/health
```

## Nota Traefik

Il compose presuppone che il tuo Traefik usi già la rete Docker esterna:

- `traefik_public`

Se sul tuo VPS la rete ha un nome diverso, va sostituito sia nel blocco `networks` sia nella label:

- `traefik.docker.network=...`
