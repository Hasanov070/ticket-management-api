# Ticket Management API

Kohne console lahiyemde istifadechi terminaldan ticket yaradir, siyahiya baxir ve statusu deyishirdi. Bu lahiyede hemin emeliyyatlari Spring Boot ile REST API formasinda yazmisham. Meselen internetle bagli problem olanda ticket yaradib, ish bashlayanda statusunu IN_PROGRESS, problem hell olunanda ise CLOSED ede bilerem.

**Melumatlar yaddashda saxlanilir.** Tetbiqi restart edende ticketler silinir ve ID saygaci yeniden 0-dan bashlayir. Ilk yaranan ticketin ID-si 1 olur.

## Lahiyeni nece ishe sala bilerem?

Java 21, Spring Boot 4.2.0, Spring Web MVC ve Bean Validation istifade etmishem. Maven Wrapper repo daxilindedir. Ilk defe ishe salanda dependency-leri yuklemek uchun internet lazimdir. Database qurmaga ehtiyac yoxdur.

Repo-nu ilk defe yukleyiremse terminalda bu emrleri yaziram.

```bash
git clone https://github.com/Hasanov070/ticket-management-api.git
cd ticket-management-api
```

Mac ve Linux-da lahiyenin esas qovlugunda bu emri ishe saliram.

```bash
sh mvnw spring-boot:run
```

Windows PowerShell-de ise `.\mvnw.cmd spring-boot:run` istifade ede bilerem.

Tetbiq ishe dushenden sonra bashqa terminalda ilk sorgunu gonderirem.

```bash
curl -i http://localhost:8080/tickets
```

Yeni bashlatdigim tetbiqde hele ticket yaratmamishamsa 200 OK ve bosh siyahi (`[]`) qayitmalidir.

## Hansi endpoint ne edir?

| Method | URL | Emeliyyat | Ugurlu cavab |
|---|---|---|---|
| GET | `/tickets` | Butun ticketleri getirir | 200 |
| GET | `/tickets?status=OPEN&priority=HIGH` | Status ve priority ile filter edir | 200 |
| GET | `/tickets/{id}` | Bir ticketi getirir | 200 |
| POST | `/tickets` | Yeni ticket yaradir | 201 + Location |
| PUT | `/tickets/{id}` | Title, description ve priority-ni yenileyir | 200 |
| PATCH | `/tickets/{id}/status` | Yalniz statusu deyishir | 200 |
| DELETE | `/tickets/{id}` | Ticketi silir | 204, body boshdur |

Her iki filter optional-dir. Meselen yalniz HIGH olan ticketleri gormek istesem `/tickets?priority=HIGH` yaziram. Iki filteri de gonderende her iki sherte uygun ticketler qayidir.

## Bir ticket uzerinde yoxlayaq

### 1. Ticket yaradiram

Postman-da `POST http://localhost:8080/tickets` sechirem. Body bolmesinde raw ve JSON sechib bu melumati gonderirem.

```json
{
  "title": "Internet Problem",
  "description": "Router is not working",
  "priority": "HIGH"
}
```

Title bosh ola bilmez ve maksimum 120 simvoldur. Description gondermesem bosh string saxlanilir. Priority uchun LOW, MEDIUM ve HIGH deyerlerinden birini gondermeliyem.

Numune olaraq ID-si 1 olan ticket uchun cavab bele olacaq. Yaranma vaxtini sistem teyin edir.

```http
HTTP/1.1 201 Created
Location: /tickets/1
Content-Type: application/json

{
  "id": 1,
  "title": "Internet Problem",
  "description": "Router is not working",
  "priority": "HIGH",
  "status": "OPEN",
  "createdAt": "2026-12-28T11:22:26"
}
```

Novbeti sorgularda 1 yerine POST cavabinda gelen ID-ni yaziram.

### 2. Melumatlari yenileyirem

`PUT /tickets/1` uchun body

```json
{
  "title": "Network Problem",
  "description": "Network cable is damaged",
  "priority": "LOW"
}
```

ID, status ve createdAt eyni qalir. Statusu deyishmek uchun ayrica PATCH yazmisham.

### 3. Statusu deyishirem

Bizim lahiyede icaze verilen kechid **OPEN → IN_PROGRESS → CLOSED → OPEN** formasindadir.

Tutaq ki yeni yaranan ticketi birbasha baglamaq isteyirem. `PATCH /tickets/1/status` sorgusunda `{"status":"CLOSED"}` gondersem 409 Conflict alacam.

```json
{
  "title": "Conflict",
  "status": 409,
  "detail": "Cannot change ticket status from OPEN to CLOSED"
}
```

Ticket hele de OPEN qalir. Indi eyni unvana bu body-ni gonderirem.

```json
{
  "status": "IN_PROGRESS"
}
```

Bu defe 200 OK aliram. Hemin sorgunu tekrar gondersem 409 qayidir. Chunki ticket artiq IN_PROGRESS veziyyetindedir.

### 4. Ticketi silirem

`DELETE /tickets/1` ugurlu olduqda 204 aliram. Sonra `GET /tickets/1` gondersem 404 qayidir. Siyahida bashqa ticket qalmasa bele `GET /tickets` 200 ve `[]` qaytarir.

## Xeta bash verende neye baxiram?

| Status | Numune |
|---|---|
| 400 Bad Request | Title boshdur, priority gonderilmeyib, JSON sehvdir ve ya ID yerine abc yazilib |
| 404 Not Found | Duzgun formatda ID gondermishem, amma ticket movcud deyil |
| 405 Method Not Allowed | GET yerine POST /tickets/1 gondermishem |
| 409 Conflict | Eyni statusu tekrar gondermishem ve ya icazesiz kechid etmishem |
| 500 Internal Server Error | Gozlenilmez xeta yaranib. Stack trace server logunda saxlanilir. |

Meselen POST zamani title olaraq yalniz space gondersem ve priority-ni qeyd etmesem, cavabda her iki field-in xetasini gore bilerem.

```json
{
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more fields are invalid",
  "errors": {
    "title": "Title is required",
    "priority": "Priority is required"
  }
}
```

## Kodu hardan oxumaga bashlayim?

| Class | Lahiyede gorduyu ish |
|---|---|
| TicketController | HTTP sorgularini qebul edir, DTO ile ishleyir ve cavabi hazirlayir |
| TicketService | Ticketin tapilmasini, deyishdirilmesini ve saxlanilmasini idare edir |
| TicketRepository | Melumatlarla hansi emeliyyatlarin aparila bileceyini mueyyen edir |
| InMemoryTicketRepository | ID yaradir ve ticketleri LinkedHashMap daxilinde saxlayir |
| Ticket | Title, priority ve status kechidlerini yoxlayir |
| TicketMapper | Ticket obyektinden TicketResponse yaradir |
| GlobalExceptionHandler | Xetalari uygun HTTP statusu ve ProblemDetail ile qaytarir |

Constructor injection, bean-lerin yaranma ardicilligi, synchronized, DTO ve validation ile bagli sechimlerimi [qeydlerimde](doc/NOTES.md) izah etmishem.

## Testleri nece ishe saliram?

### Maven

```bash
sh mvnw test
```

Windows PowerShell-de `.\mvnw.cmd test` yaziram. Bu emrle 10 test ishe dushur.

| Test | Say | Neyi yoxlayiram? |
|---|---:|---|
| `TicketServiceTest` | 8 | Her test uchun yeni repository yaradib biznes qaydalarini Spring olmadan yoxlayiram. |
| `TicketControllerTest` | 1 | MockMvc ile `POST /tickets` gonderib 201 Created, Location header-i, ID ve OPEN statusunu yoxlayiram. |
| `contextLoads()` | 1 | Spring context-in problemsiz achildigini yoxlayiram. |

Yalniz Controller testini ishe salmaq istesem bu emri yaziram. Bunun uchun tetbiqi ayrica run etmeye ehtiyac yoxdur.

```bash
sh mvnw -Dtest=TicketControllerTest test
```

### Postman Collection

[Ticket Management API](postman/collections/Ticket%20Management%20API) collection-unda 17 request ve 67 test var. Request-ler ve Post-response scriptleri YAML fayllarinda saxlanilir.

1. Spring Boot tetbiqini ishe saliram.
2. Postman-da repo qovlugunu Local View-da achiram. Collections bolmesinden Ticket Management API-ni sechirem.
3. Variables bolmesinde `baseUrl` deyerinin `http://localhost:8080` oldugunu yoxlayiram. `ticketId`-ni ilk POST avtomatik doldurur.
4. Run vasitesile 01-den 17-ye kimi butun requestleri bir iteration ile ardicil ishe saliram.
5. Test Results bolmesinde gozlediyim netice 67/67 PASS-dir. 400, 404 ve 409 gozleyen testlerde hemin statuslarin qayitmasi ugurlu neticedir.

04-cu request OPEN ve HIGH olan ticketi axtarir. 05-ci request priority-ni LOW edir, 07-ci ise statusu IN_PROGRESS edir. Ona gore 04-cu testi daha sonra tek ishe salsam evvel yaratdigim ticket filtere dushmeye biler. 14-cu request ise 999999 ID-li ticketin movcud olmadigini ferz edir.
