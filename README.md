# SKInstructor-catalog
Ta repozitorij vsebuje mikrostoritev za katalog učiteljev (catalog service).

Mikrostoritev `catalog-service` je del porazdeljene spletne aplikacije **SKInstructor**, namenjene iskanju in rezervaciji smučarskih učiteljev. Storitev skrbi za upravljanje profilov smučarskih učiteljev, njihovih lokacij (smučišč), jezikovnih znanj, licenc in urnih postavk.

## Ekipa in lastništvo

* **Lastnik storitve (`catalog-service`):** Lina Herman

## Tehnološki sklad

* **Jezik:** Java 25 LTS
* **Ogrodje:** Quarkus 3.40 (Jakarta REST, CDI) 
* **Gradnja:** Maven (`./mvnw`)
* **Podatkovni nivo:** PostgreSQL z JPA (Panache), migracije z Liquibase
* **API specifikacija:** OpenAPI 3.1 (`openapi.yaml`)

## REST API končne točke

Osnovna pot: `/api/v1`

* `GET /teachers` — Pridobi seznam učiteljev z možnostjo filtriranja (`resort`, `maxPrice`, `language`).
* `GET /teachers/{id}` — Podrobnosti posameznega učitelja.
* `POST /teachers` — Registracija novega smučarskega učitelja.
* `PUT /teachers/{id}` — Posodobitev podatkov obstoječega učitelja.
* `DELETE /teachers/{id}` — Izbris profila učitelja.

Celotna pogodba vmesnika je definirana v datoteki `openapi.yaml`.

## Struktura modulov

* `catalog-persistence` — entiteta in `TeacherRepozitorij` z mock implementacijo
* `catalog-services` — poslovna logika (CDI zrna) in unit testi
* `catalog-api` — REST vmesniki, generirani iz `openapi.yaml`, in njihova implementacija
* `catalog-jpa` — Panache repozitorij (`TeacherJpaRepozitorij`) in Liquibase changelog

## Lokalni zagon in razvoj

### Predpogoji
* Nameščen JDK 25
* Nameščen Docker (za lokalno instanco baze PostgreSQL in Dev Services)

### Zagon v razvojnem načinu
```bash
./mvnw install -DskipTests
cd catalog-api
../mvnw quarkus:dev
```
Aplikacija je nato dosegljiva na `http://localhost:8080/api/v1/teachers`.

### Testi
```bash
./mvnw verify
```

### Podatkovna baza (PostgreSQL v Dockerju)

Za razvoj potrebuješ Docker. Bazo zaženeš iz korena projekta:

```bash
docker compose up -d
```

Podatki za povezavo (samo za lokalni razvoj):

| Nastavitev | Vrednost |
|---|---|
| Gostitelj | `localhost` |
| Vrata | `5432` |
| Baza | `catalog_db` |
| Uporabnik | `catalog` |
| Geslo | `catalog` |

Ustavitev baze: `docker compose down` (podatki ostanejo). Z `docker compose down -v` se izbrišejo tudi podatki.

Aplikacija se v razvojnem načinu (`quarkus:dev`) poveže na to bazo, struktura tabel se ustvari z Liquibase ob zagonu. Pri testih (`./mvnw verify`) Quarkus bazo zažene sam (Dev Services), zato mora teči Docker.

## Docker slika

Storitev je zapakirana z večstopenjskim `Dockerfile` (stopnja 1: gradnja z Mavnom, stopnja 2: izvajanje na JRE).

```bash
docker build -t catalog-service:local .
docker compose --profile app up --build -d
```

Aplikacija je nato na `http://localhost:8080/api/v1/teachers`. Ustavitev: `docker compose --profile app down`.

Konfiguracija baze se v vsebniku poda s spremenljivkami okolja `QUARKUS_DATASOURCE_JDBC_URL`, `QUARKUS_DATASOURCE_USERNAME` in `QUARKUS_DATASOURCE_PASSWORD`. Testi se ne izvajajo med gradnjo slike, ampak v CI.