# Archivio DB Service

Progetto Maven multi-modulo creato a partire dall'applicazione allegata `Archivio.zip`.

## Obiettivo

Separare la persistenza in un microservizio Spring Boot Java 21 che espone API REST verso un database PostgreSQL esterno e configurabile.

Alla build Maven il progetto produce:

- `archivio-db-server.jar`: microservizio Spring Boot eseguibile
- `archivio-db-client.jar`: client Java per richiamare le API del server

## Moduli

### 1. `archivio-db-server`
Microservizio Spring Boot 4.0.2 con:
- Spring Web
- Spring Data JPA
- Flyway
- PostgreSQL
- endpoint REST su `/archivio-db/api/immagini`

### 2. `archivio-db-client`
Client Java con `RestClient` che incapsula le chiamate REST verso il server.
È impacchettato come jar eseguibile shaded e contiene anche una semplice CLI di test.

## Modello dati ricostruito dall'app originale

Tabella: `immagini`

| Colonna | Tipo | Significato |
|---|---|---|
| `id` | `bigserial` | chiave primaria |
| `nome` | `varchar(500)` | nome/descrizione immagine |
| `file` | `bytea` | contenuto binario |
| `riga` | `integer` | riga logica di visualizzazione |
| `ts_ins` | `timestamptz` | timestamp inserimento |

## API esposte dal server

Base path di default: `/archivio-db`

### Ricerca paginata e filtrata
`GET /api/immagini?id=&fileName=&numberOfRow=&page=0&size=20&sort=id,asc`

### Dettaglio per id
`GET /api/immagini/{id}`

### Prossimo numero riga
`GET /api/immagini/next-row`

### Inserimento
`POST /api/immagini`

Body:
```json
{
  "fileName": "foto.png",
  "data": "...byte[] serializzato in base64 dal client JSON...",
  "numberOfRow": 1
}
```

### Sostituzione completa record
`PUT /api/immagini/{id}`

### Aggiornamento soli metadati
`PUT /api/immagini/{id}/metadata`

### Cancellazione
`DELETE /api/immagini/{id}`

## Configurazione PostgreSQL

Nel server si usano queste variabili ambiente:

- `ARCHIVIO_DB_URL`
- `ARCHIVIO_DB_USERNAME`
- `ARCHIVIO_DB_PASSWORD`
- `SERVER_PORT`

Valori di default nel file `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/archivio
    username: archivio
    password: archivio
```

## Creazione tabella

La tabella **non** viene creata da Hibernate.

È gestita da **Flyway** tramite lo script:

`archivio-db-server/src/main/resources/db/migration/V1__create_immagini.sql`

Quindi al bootstrap dell'applicazione, se il database è raggiungibile e l'utente ha i permessi necessari, Flyway crea automaticamente la tabella e gli indici.

## Build Maven

Da root progetto:

```bash
mvn clean package
```

Output atteso:

- `archivio-db-server/target/archivio-db-server.jar`
- `archivio-db-client/target/archivio-db-client.jar`

## Avvio server

```bash
java -jar archivio-db-server/target/archivio-db-server.jar
```

Oppure:

```bash
ARCHIVIO_DB_URL=jdbc:postgresql://localhost:5432/archivio \
ARCHIVIO_DB_USERNAME=archivio \
ARCHIVIO_DB_PASSWORD=archivio \
java -jar archivio-db-server/target/archivio-db-server.jar
```

## Uso del client

CLI di test:

```bash
java -jar archivio-db-client/target/archivio-db-client.jar http://localhost:8080/archivio-db
```

Uso programmatico:

```java
ArchivioDbClientProperties properties = new ArchivioDbClientProperties();
properties.setBaseUrl("http://localhost:8080/archivio-db");

ArchivioDbClient client = new ArchivioDbClient(properties);
Integer nextRow = client.getNextRowNumber();
```

## Nota importante sulla build in questo ambiente

La build Maven non è stata eseguita qui perché nel container di lavoro non è presente il comando `mvn`.
La struttura del progetto, i `pom.xml`, il codice sorgente e le convenzioni di output dei jar sono già predisposti per la build su una macchina con Maven installato.
