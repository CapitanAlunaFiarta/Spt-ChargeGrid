# ChargeGrid

Platformă pe microservicii Spring Boot pentru gestiunea stațiilor de încărcare a vehiculelor electrice.
Proiect de Software pentru Telecomunicații 2026–2027, UniTBv. Echipa: Sebi, Adi, Ayan, Cosmin.

Proiectarea (bază de date, UML, API) este în raportul tehnic; codul o urmează.

## Structura

| Modul | Port | Ce face | Responsabil |
| --- | --- | --- | --- |
| `api-gateway` | 8080 (singurul public) | Rutează `/api/**` către servicii | Sebi |
| `identity-service` | 8081 | Conturi, roluri, login, emitere JWT | Adi |
| `station-service` | 8082 | Stații, conectori, tarife | Ayan |
| `booking-service` | 8083 | Vehicule, rezervări, sesiuni, facturi, statistici | Cosmin |
| `common` | – | Securitate JWT, tratarea erorilor, paginare (folosit de cele 3 servicii) | Adi |

Fiecare serviciu are straturile din curs: `controller` → `service` → `repository` → `entity`, plus `dto`.
Bazele de date: `identity_db`, `station_db`, `booking_db` în același container MySQL 8.
Structura tabelelor e în [`db/schema.sql`](db/schema.sql).

## Pornire cu Docker (recomandat)

Ai nevoie de Docker Desktop.

```bash
cp .env.example .env          # pe Windows: copy .env.example .env
docker compose up -d --build  # prima dată durează câteva minute (descarcă dependențele Maven)
docker compose ps             # toate cele 5 containere trebuie să fie "running"
docker compose logs -f booking-service   # loguri, dacă ceva nu merge
```

API-ul răspunde la `http://localhost:8080`. Oprire: `docker compose down` (datele rămân în volumul `mysql-data`;
`docker compose down -v` le șterge).

Conturi create automat (parolele din `.env`):

| Email | Parolă implicită | Rol |
| --- | --- | --- |
| `admin@chargegrid.ro` | `admin123` | ROLE_ADMIN |
| `operator@chargegrid.ro` | `operator123` | ROLE_OPERATOR |

Șoferii își fac cont cu `POST /api/auth/register`. La prima pornire, station-service creează 2 tarife și 3 stații demo.

## Pornire din IntelliJ (fără Docker)

1. Deschide folderul ca proiect Maven (fișierul `pom.xml` din rădăcină). JDK 21.
2. Rulează în ordine `IdentityApplication`, `StationApplication`, `BookingApplication`, `GatewayApplication`
   (deschide clasa și apasă Run). Nu e nevoie de MySQL: fără `DB_URL`, fiecare serviciu folosește o bază H2
   în memorie, iar datele demo se recreează la fiecare pornire.

Pentru MySQL local, pune în configurația de rulare variabilele `DB_URL` (ex. `jdbc:mysql://localhost:3306/identity_db?createDatabaseIfNotExist=true`),
`DB_USER`, `DB_PASSWORD`. În Docker și pe Azure se folosește mereu MySQL.

Dacă rularea Maven din IntelliJ dă „'mvnw.cmd' is not recognized”: Settings → Build Tools → Maven → Maven home path → Bundled (Maven 3).

## Interfața web

Deschide `http://localhost:8080` după ce rulează toate serviciile. Pagina (în `api-gateway/src/main/resources/static/index.html`)
folosește doar API-ul REST: login, stații, rezervări, încărcare, facturi și, pentru admin, statistici și utilizatori.
Butoanele *Admin* și *Operator* completează conturile demo; un șofer își face cont din pagină.

## Testare

**Postman:** importă `postman/ChargeGrid.postman_collection.json` și rulează toată colecția (*Run collection*).
Are 35 de cereri cu teste: login, roluri (401/403), stații, rezervare, rezervare suprapusă (409), pornire și oprire
sesiune, factură (30.5 kWh × 2.00 RON = 61.00), plată, statistici. Pentru cloud, schimbă variabila `baseUrl`.

Din linia de comandă: `npx newman run postman/ChargeGrid.postman_collection.json`

**Teste unitare:** `./mvnw test` (Windows: `mvnw.cmd test`).

**Simulatorul de încărcător** (Python 3, fără pachete în plus) trimite mesajele unei stații, ca în OCPP:

```bash
python scripts/charger_simulator.py status 3 OUT_OF_SERVICE   # stația raportează conectorul 3 defect
python scripts/charger_simulator.py charge 5 --kwh 24.5       # contorizează sesiunea 5 și o oprește
```

## API, pe scurt

Toate cererile, în afară de `/api/auth/**`, cer antetul `Authorization: Bearer <token>`.

| Resursă | Endpoint-uri |
| --- | --- |
| Autentificare | `POST /api/auth/register`, `POST /api/auth/login` |
| Utilizatori | `GET /api/users/me`; ADMIN: `GET /api/users`, `PATCH/DELETE /api/users/{id}` |
| Stații | `GET /api/stations?city=&connectorType=&status=&page=&size=`, `GET /api/stations/{id}`; OPERATOR/ADMIN: `POST`, `PUT`; ADMIN: `DELETE` |
| Conectori | `GET/POST /api/stations/{id}/connectors`, `GET /api/connectors/{id}`, `PATCH /api/connectors/{id}` (status) |
| Tarife | `GET /api/tariffs`; OPERATOR/ADMIN: `POST`, `PUT /api/tariffs/{id}` |
| Vehicule | DRIVER: `GET/POST /api/vehicles`, `PUT/DELETE /api/vehicles/{id}` |
| Rezervări | `GET /api/reservations?status=`; DRIVER: `POST`, `PATCH /{id}` cu `{"status":"CANCELLED"}` |
| Sesiuni | DRIVER: `POST /api/sessions`; `PATCH /api/sessions/{id}` cu `{"energyKwh": 30.5}` (emite factura); `GET` |
| Facturi | `GET /api/invoices?paymentStatus=`, `GET /{id}`; DRIVER: `PATCH /{id}` cu `{"paymentStatus":"PAID"}` |
| Statistici | ADMIN: `GET /api/stats` |

Erorile au corp JSON: `{"timestamp", "status", "error", "message", "path"}`.

## Deploy pe Azure (VM + Docker Compose)

Cu [Azure CLI](https://learn.microsoft.com/cli/azure/) și contul Azure for Students:

```bash
az login
az group create --name chargegrid-rg --location westeurope
az vm create --resource-group chargegrid-rg --name chargegrid-vm --image Ubuntu2404 \
  --size Standard_B2s --admin-username azureuser --generate-ssh-keys
az vm open-port --resource-group chargegrid-rg --name chargegrid-vm --port 8080
ssh azureuser@<IP-ul public afișat>
```

Pe mașina virtuală:

```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER && newgrp docker
git clone <adresa repository-ului> chargegrid && cd chargegrid
cp .env.example .env && nano .env   # parole noi și un JWT_SECRET nou!
docker compose up -d --build
```

Apoi în Postman `baseUrl = http://<IP-ul public>:8080`. După o modificare: `git pull && docker compose up -d --build`.
Mașina se oprește din portal sau cu `az vm deallocate`, ca să nu consume creditul.

## Ce nu face (încă)

- Rezervările trecute nu expiră automat (statusul EXPIRED există, dar nu e setat de un job).
- Un operator poate modifica orice stație, nu doar pe ale lui.
- Ștergerea unui utilizator nu șterge vehiculele și rezervările lui din booking-service (alte baze de date).
- Gateway-ul nu are HTTPS; pe Azure se poate pune în față un reverse proxy (Caddy, nginx) cu certificat.
