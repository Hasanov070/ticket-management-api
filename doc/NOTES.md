# Ticket Management API — Lahiyeni yazanda ne oyrenmisham?

Kohne console lahiyemde men ticket yaratmaq istedikde terminalda sechim edirdim. Scanner vasitesile title, description, priority ve ID-ni daxil edirdim. TicketMenu da gedib TicketService daxilinde olan metodu chagirirdi.

Indi men Postman-da Send duymesine basiram, ticket yaranir. Bes arada ne bash verir? Menim uchun bunu basha dushmeyin en rahat yolu bir ticket yaradib hemin ticketin ustunden getmek oldu.

## 1. HTTP ve REST

### Men Postman-dan ne gonderirem, mene ne qayidir?

Meselen internet ishlemir ve men bununla bagli ticket yaratmaq isteyirem.

```http
POST /tickets HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
    "title": "Internet Problem",
    "description": "Router is not working",
    "priority": "HIGH"
}
```

Burda menim URL-im `http://localhost:8080/tickets` olur. POST menim method-umdur, yeni men servere bildirirem ki yeni ticket yaratmaq isteyirem. Header daxilinde `Content-Type: application/json` yazmaqla gonderdiyim melumatin formatini bildirirem. Yuxarida yazdigim title, description ve priority ise request body daxilinde gedir.

Tutaq ki mene 13 nomreli ticket qayitdi.

```http
HTTP/1.1 201 Created
Location: /tickets/13
Content-Type: application/json

{
    "id": 13,
    "title": "Internet Problem",
    "description": "Router is not working",
    "priority": "HIGH",
    "status": "OPEN",
    "createdAt": "2026-12-28T11:22:26"
}
```

201 status code vasitesile bilirem ki ticket yaranib. Bes yaratdigim ticketi hardan tapa bilerem? Bunun uchun response header daxilinde Location var. Men hemin unvana GET gondersem yaratdigim ticketi elde edecem. Ashagida gorduyum JSON ise response body-dir.

### Neye gore /getTicketById?id=13 yazmadiq?

Bizim lahiyede ticket bir resource-dur. Men `/tickets/13` yazanda artiq hansi ticketden sohbet getdiyi bellidir. Indi hemin ticketi gormek isteyiremse GET, silmek isteyiremse DELETE gonderirem. Ona gore URL daxilinde yeniden getTicketById yazmaga ehtiyac qalmir.

| Method | Menim lahiyemde ne edir? | Idempotentdir? |
|---|---|---|
| GET | Bir ticketi ve ya siyahini getirir | Beli |
| POST | Her ugurlu sorguda yeni ticket yaradir | Xeyr |
| PUT | Title, description ve priority-ni birlikde yenileyir | Beli |
| PATCH | Bizde yalniz statusu deyishir | Umumi halda zemanet yoxdur |
| DELETE | ID-ye esasen ticketi silir | Beli |

### Birinci DELETE 204, ikinci DELETE 404 qaytarirsa nece idempotent olur?

Men 13 nomreli ticketi sildim, 204 aldim. Yeniden silmek istedim, 404 aldim. Indi her iki emeliyyatdan sonra sistemde 13 nomreli ticket var? Yoxdur. Idempotent deyende eyni sorgunu bir ve ya bir neche defe gonderende serverde ne etmek istemishemse onun son neticesine baxiram. Cavab kodlari ferqli ola biler.

POST-da ise eyni melumatlari iki defe gondersem iki ayri ticket yaranacaq. Bizim PATCH-de eyni statusu tekrar gondersem 409 gelecek, amma status ikinci defe deyishmeyecek.

### Status code-lari oz lahiyemde nece ayiriram?

- **2xx** — emeliyyat ugurla neticelenib. GET, PUT ve PATCH-de 200, POST-da 201, DELETE-de 204 aliram. 204 olanda body bosh olur.
- **4xx** — meselen sehv ID formati 400, movcud olmayan ticket 404, icaze verilmeyen status kechidi 409 qaytarir.
- **5xx** — meselen proqram daxilinde gozlemediyim bir xeta yaranarsa 500 qaytariram.

Hech bir ticket olmayanda `GET /tickets` mene 200 ve `[]` qaytarir. Chunki siyahini istedim, siyahi da boshdur. Amma konkret `GET /tickets/13` gondersem ve 13 nomreli ticket yoxdursa 404 qayidir.

## 2. Spring, IoC ve DI

### Kohne lahiyede new TicketService() yazirdim. Indi bes bu obyekti kim yaradir?

Tetbiqi bashladanda main daxilinde bu setir ishe dushur.

```java
SpringApplication.run(TicketManagementApiApplication.class, args);
```

Spring Boot vasitesile Spring lahiyesini konfiqurasiya edib ishe saliram. Meselen Tomcat-i ozum ayrica qurmadim. Spring Web MVC dependency-si ve auto-configuration sayesinde embedded Tomcat ishe dushur.

`@SpringBootApplication` daxilinde esas 3 hisseni oyrenmishem.

- `@SpringBootConfiguration` esas konfiqurasiya classini bildirir.
- `@ComponentScan` esas package ve alt package-lerdeki uygun classlari tapir.
- `@EnableAutoConfiguration` elave etdiyim dependency-lere ve movcud konfiqurasiyaya uygun komponentleri hazirlayir.

Spring-in yaradib idare etdiyi obyekte bean deyirik. Bu bean-leri idare eden container ApplicationContext-dir. Evvel obyektleri ozum yaradib bir-birine otururdum. Indi bu ishi Spring-e vermishem. IoC-ni oz lahiyemde bele basha dushurem.

Amma her obyekti Spring yaratmir. Meselen TicketService-i Spring yaradir, Service daxilinde ise her yeni ticket uchun men ozum `new Ticket(...)` yazmisham.

### Constructor injection neye gore lazimdir?

```java
private final TicketRepository ticketRepository;

public TicketService(TicketRepository ticketRepository) {
    this.ticketRepository = ticketRepository;
}
```

Sual yarana biler ki her iki terefde ticketRepository yazilib, bunlarin ferqi nedir? Soldaki `this.ticketRepository` class daxilinde olan field-dir. Sagdaki ise constructor-a gonderilen parametrdir. Burda ikinci repository yaranmir. Eyni obyekte olan reference-i field-de saxlayiram.

Service-in ticketi saxlamasi uchun repository lazimdir. Bu mecburi dependency oldugu uchun constructor vasitesile qebul edirem. Bele olanda classa baxan kimi mene ne lazim oldugu gorunur, field-i final yaza bilirem, testde de istediyim implementation-u ozum oture bilirem. Field injection-da ise obyekt yaranandan sonra dependency field-e verilir. Bir constructor oldugu uchun elave olaraq `@Autowired` yazmaga ehtiyac yoxdur.

### Bean-ler hansi ardicilliqla yaranir?

Spring olmasa bu 3 obyekti ozum bele yaradardim.

```java
TicketRepository repository = new InMemoryTicketRepository();
TicketService service = new TicketService(repository);
TicketController controller = new TicketController(service);
```

1. InMemoryTicketRepository yaratmaq uchun bu iki classdan hech biri lazim deyil.
2. TicketService yaratmaq uchun mene repository lazimdir.
3. TicketController yaratmaq uchun ise hazir service lazimdir.

Bu ardicilliq constructor-larin bir-birinden asililigina gore yaranir. HTTP sorgusu gelende ise evvel Controller Service-i, Service de Repository-ni chagirir. Bu iki ardicilligi bir-biri ile qarishdirmamaq lazimdir.

`@Service`-i silsem ne olar? Bashqa yerde TicketService bean-i qeydiyyatdan kechirmemishemse Spring Controller-in constructor-una verecek TicketService tapa bilmeyecek. Tetbiq start olanda xeta alacam. Xeta mesajinda hansi classin constructor-una hansi tip bean lazim olduguna baxaram.

## 3. Ticketleri harda saxlayiram?

Kohne lahiyede Map TicketService daxilinde idi. Indi Service-de TicketRepository interface-i var. Interface-de hansi emeliyyatlarin lazim oldugunu yazmisham. Bu emeliyyatlarin Map ile nece yerine yetirildiyini InMemoryTicketRepository daxilinde yazmisham.

```java
private final Map<Long, Ticket> tickets = new LinkedHashMap<>();
private long sequence = 0;
```

`@Repository` Spring-e bu classin melumatlarin saxlanilmasi ile meshgul oldugunu bildirir. `implements` vasitesile TicketRepository-deki metodlari yerine yetirirem. `@Override` yazanda compiler de metodun imzasinin uygun olub olmadigini yoxlayir.

### Neye gore LinkedHashMap sechdim?

Men ticketi ID ile axtariram. Ona gore key olaraq Long, value olaraq Ticket saxlayiram. ID ile axtarish orta hesabla O(1)-dir. LinkedHashMap elave etdiyim ardicilligi de qoruyur. Meselen 105, 102, 109 ardicilligi ile elave etsem eyni ardicilliqla qayidacaq. Bu ID-ye gore siralamaq demek deyil.

### Map final-dirsa nece ora melumat elave edib sile bilirem?

`private` field-e kenardan birbasha girishi mehdudlashdirir. `final` ise tickets deyishenine yeniden bashqa Map menimsetmeye imkan vermir. Men `tickets.put(...)` ve ya `tickets.remove(...)` yazanda Map-in ichindeki melumat deyishir. Reference eyni qalir.

### Repository daxilindeki metodlar

| Metod | Nece ishleyir? |
|---|---|
| `nextId()` | `++sequence` evvel artirir sonra qaytarir. 0-dan bashladigima gore ilk ID 1 olur. |
| `save(ticket)` | `tickets.put(ticket.getId(), ticket)` yaziram. Key movcuddursa evvelki value evez olunur. |
| `findById(id)` | `Optional.ofNullable(tickets.get(id))` yaziram. Ticket yoxdursa bosh Optional qayidir. |
| `findAll()` | `new ArrayList<>(tickets.values())` vasitesile yeni siyahi qaytariram. |
| `deleteById(id)` | `tickets.remove(id) != null` mene ticketin silinib silinmediyini bildirir. |

Neye gore `size() + 1` yazmadiq? Tutaq ki 1, 2, 3 ID-li ticketler var. 2-ni sildim. Size 2 oldu. Ustune 1 gelsem 3 alacam. Amma mende artiq 3 nomreli ticket var. Bu zaman put evvelki ticketin ustune yaza biler. Saygac istifade etdikde ise 4 aliram. Tetbiqi restart edende hem Map hem de saygac sifirlanir.

Silende evvel ID-ni axtarib sonra remove etmeye ehtiyac yoxdur. Remove silinen obyekti qaytarir. Men Map-de null value saxlamadigima gore null qayidirsa bilirem ki hemin ID tapilmadi.

### Shallow copy nedir?

Men `findAll()` ile aldigim siyahini clear etsem repository daxilindeki Map boshalmayacaq. Bes siyahinin ichindeki bir ticketin statusunu deyishsem? Hem Map hem de yeni siyahi eyni Ticket obyektine reference saxlayir. Ona gore hemin obyektde olan deyishiklik her iki terefden gorunecek. Buna shallow copy deyirik. Deep copy etseydim deyishe bilen obyektlerin de ayrica kopyasini yaratmali idim.

### Repository-de synchronized varsa Service-de neye gore yeniden yazmisham?

Kohne console-da emeliyyatlari bir-bir edirdim. Burda ise eyni anda bir neche user sorgu gondere biler. Service ve Repository default olaraq singleton bean-dir. Eyni ApplicationContext daxilinde hemin bean-lerin instance-lari sorgular arasinda paylashilir. LinkedHashMap ozu thread-safe deyil.

Meselen iki thread saygaci eyni anda 5 oxusa her ikisi 6 hesablaya biler. Bu race condition numunesidir. Repository-de synchronized yazmaqla eyni instance uzerinde nextId emeliyyatini qoruyuram.

Amma men statusu deyishende evvel ticketi tapiram, sonra kechidi yoxlayiram, deyishirem ve DTO hazirlayiram. `findById()` biten kimi repository-nin lock-u achilir. Hemin vaxt bashqa thread de eyni ticketi goture biler. Ona gore Service daxilinde bu addimlari bir lock altinda yerine yetirirem. Bunun ishlemeyi uchun butun emeliyyatlar eyni Service-den kechmelidir.

Menfi terefi odur ki oxuma emeliyyatlari da bir-birini gozleyir. Alternativ olaraq ConcurrentHashMap ve ID uchun AtomicLong istifade ede bilerdim. Amma elave olunma ardicilligini ve Ticket obyektinin bir neche addimda deyishmesini yenede ayrica nezere almali idim.

## 4. Ticket yaradanda hansi class ne edir?

Men Postman-da Send duymesine basandan sonra sorgunun yolunu bele izah ede bilerem.

1. Tomcat HTTP sorgusunu qebul edir. DispatcherServlet vasitesile uygun Controller metodu tapilir.
2. Controller metodu chagirilmamishdan evvel Spring MVC request body-ni oxuyur. Jackson JSON-dan CreateTicketRequest obyekti yaradir. JSON melumati metn formasinda saxlayan ve oturen formatdir. JSON-un Java obyektine chevrilmesine deserialization deyirik.
3. `@Valid` vasitesile DTO daxilinde yazdigim qaydalar yoxlanilir. Sehv varsa bizim createTicket metodunun ichine girmirik.
4. TicketController title, description ve priority-ni TicketService-e oturur.
5. Service repository-den ID alir ve yeni Ticket yaradir. Constructor statusu OPEN edir, createdAt uchun cari vaxti goturur.
6. Repository ticketi Map-de saxlayir. TicketMapper getter-ler vasitesile melumatlari oxuyub TicketResponse yaradir.
7. Controller 201 statusunu, Location header-i ve body-ni hazirlayir. Jackson TicketResponse obyektini JSON-a chevirir. Buna serialization deyirik.

Burda mene evvel qarishiq gelen hisse Jackson ile Mapper idi. Menim yazdigim Mapper Java obyektinden bashqa Java obyekti yaradir. JSON-a chevirme ishini ise Jackson gorur.

### Controller daxilinde hansi melumati hardan gotururem?

| Sorgu | Ne edir? |
|---|---|
| GET /tickets | Butun ticketleri getirir. |
| GET /tickets?status=OPEN&priority=HIGH | `@RequestParam` ile filterleri gotururem. Ikisi de optional-dir. |
| GET /tickets/{id} | `@PathVariable` ile ID-ni gotururem. |
| POST /tickets | `@RequestBody` ile CreateTicketRequest qebul edirem. |
| PUT /tickets/{id} | ID URL-den, yeni melumatlar UpdateTicketRequest-den gelir. |
| PATCH /tickets/{id}/status | ID URL-den, status ChangeStatusRequest-den gelir. |
| DELETE /tickets/{id} | Silmek uchun ID kifayet edir. Body gondermirem. |

Filterde status null olsa statusa gore mehdudiyyet qoymuram. Priority uchun de eyni qaydani yazmisham. Her ikisi gonderilse `matchesStatus && matchesPriority` sherti ile ikisine de uygun olan ticketleri qaytariram.

### created(location).body(response) ne edir?

```java
URI location = URI.create("/tickets/" + response.id());
return ResponseEntity.created(location).body(response);
```

Tutaq ki response.id() mene 13 qaytardi. Onda location `/tickets/13` olacaq. Sual yarana biler ki created yazanda ticket burda yaranir? Ticket artiq Service daxilinde yaranib.

`created(location)` mene 201 ve Location header-i teyin olunmush builder qaytarir. `body(response)` hemin builder uzerinde chagirilir. Bunu uzun formada bele de yaza bilerem.

```java
ResponseEntity.BodyBuilder builder = ResponseEntity.created(location);
ResponseEntity<TicketResponse> result = builder.body(response);
return result;
```

DELETE-de ise `ResponseEntity.noContent().build()` yaziram. Ticketi silmishem ve geri gondereceyim melumat yoxdur. Ona gore 204 qaytarib body olmadan cavabi tamamlayiram. Service-de `void` metod deyer qaytarmir. Controller-de `ResponseEntity<Void>` yazanda ise HTTP cavabi qaytariram, sadece body bosh olur.

## 5. Ticket classi ve DTO

### Neye gore hem TicketService hem de Ticket daxilinde updateTicket var?

Service ID-ye gore hansi ticketi deyisheceyimi tapir. Entity ise oz daxilindeki melumatlarin nece deyisheceyini yoxlayir. Meselen priority null olsa evvelki title-in da deyishmesini istemirem. Ona gore evvel yoxlamalari edirem, sonra fieldlere deyer verirem.

Bes constructor-un ichinde neye gore updateTicket chagirmisham? Yeni ticket yaradanda da title, description ve priority uchun eyni qaydalar var. Eyni kodu iki defe yazmamaq uchun hemin metoddan istifade etmishem. Buna DRY deyilir.

- `id` musbet olmalidir. `id == null || id <= 0` yazanda birinci shert dogrudursa ikinci yoxlanilmir. Belelikle null olan Long-u reqemle muqayise etmirem.
- `title.trim()` evvelde ve axirda olan boshluqlari silir. Description null gelse bosh string saxlayiram.
- ID ve createdAt final-dir. Movcud ticketi update edende yeni Ticket yaratmadigim uchun yaranma tarixi ve status qorunur.
- Ticket classinin ozunun final olmasi ondan bashqa class toretmeye imkan vermir. Bu, ichindeki butun fieldlerin final olmasi demek deyil.

TicketPriority daxilinde LOW, MEDIUM, HIGH var. TicketStatus daxilinde ise OPEN, IN_PROGRESS, CLOSED var. Enum hansi deyerlerin mumkun oldugunu bildirir. **OPEN → IN_PROGRESS → CLOSED → OPEN** kechidini ise Ticket daxilinde `changeTicketStatus()` yoxlayir. Adi setStatus yazsaydim bu qaydani kenardan kechmek olardi.

### Ticket varsa neye gore elave olaraq DTO yaratmisham?

Ticket constructor-u menden ID isteyir. Amma user yeni ticket yaradanda ID gondermemelidir. Ona gore POST body-ni birbasha Ticket-e map etsem constructor-un teleb etdiyi melumatla gelen melumat uygun gelmeye biler. ID-ni Service repository-den alir.

| Record | Ichinde ne var? |
|---|---|
| CreateTicketRequest | title, description, priority |
| UpdateTicketRequest | title, description, priority |
| ChangeStatusRequest | status |
| TicketResponse | id, title, description, priority, status, createdAt |

Create ve Update indi eyni gorunur. Sabah update zamani description mecburi olsa sadece UpdateTicketRequest-i deyishe bilerem. Entity-ni birbasha qaytarsam gelecekde elave etdiyim daxili melumat da tesadufen cliente gede biler. TicketResponse ile hansi melumatlari gondereceyimi ozum sechirem.

Record-da constructor, accessor, equals, hashCode ve toString-i Java hazirlayir. Ona gore `request.getTitle()` yerine `request.title()` yazmisham. Record-un komponentlerine yeniden deyer menimsede bilmirem. Amma ichinde deyishe bilen obyekt olsaydi hemin obyektin ichini deyishmek mumkun olardi.

### User ozunden ID ve status gonderse ne olacaq?

Bunu yoxlamaq uchun POST-da bele melumat gondermishdik.

```json
{
    "id": 999,
    "status": "CLOSED",
    "title": "wifi",
    "priority": "HIGH"
}
```

Neticede ID 1, status OPEN qayitdi. Hazirki konfiqurasiyada elave fieldler nezere alinmir. Menim uchun esas odur ki ID-ni sistem versin ve yeni ticket OPEN yaransin. Elave fieldleri 400 ile redd etmek istesem Jackson-da bunu ayrica konfiqurasiya edib test etmeliyem.

Kohne console lahiyemde user ID verdiyi uchun eyni ID meselesi var idi. Bele bir API-de duplicate ID exception-u idare olunmasa 500 qayida bilerdi. Movcud ID ile konflikt oldugu uchun 409 secherdim. Hazirki lahiyede ise iki eyni POST gondersem iki ferqli ID yaranir.

## 6. Validation ve Exception Handling

### Neye gore hem DTO hem de Entity daxilinde validation yazmisham?

Men testde birbasha `service.createTicket(" ", "", HIGH)` chagira bilirem. Burda ne Controller var ne de @Valid ishleyir. Entity-de yoxlama olmasa bele bir ticket yarana biler. Ona gore DTO-da userden gelen melumati, Entity-de ise obyektin oz qaydalarini yoxlayiram.

| Deyer | @NotNull | @NotEmpty | @NotBlank |
|---|---|---|---|
| null | Kechmir | Kechmir | Kechmir |
| `""` | Kechir | Kechmir | Kechmir |
| `"   "` | Kechir | Kechir | Kechmir |
| `"Router"` | Kechir | Kechir | Kechir |

Space de simvoldur. 3 defe space bassam uzunluq 3 olacaq. Ona gore title uchun @NotBlank sechmishem. Priority ve status enum oldugu uchun @NotNull istifade edirem.

Evvel 120-ni 3 yerde yazmishdim. Sabah limit 200 olsa birini deyishib digerini unuda bilerem. Ona gore Ticket daxilinde `public static final int MAX_TITLE_LENGTH = 120;` yazmisham. Static oldugu uchun obyekt yaratmadan her iki DTO-da istifade edirem.

```java
@Size(max = Ticket.MAX_TITLE_LENGTH, message = "Title cannot exceed {max} characters")
```

`{max}` yerine limitin deyeri yazilir. 120 simvol kechir, 121 kechmir. @Size tekbashina null-u redd etmir.

### Postman-da neye gore 400 yerine 405 aldim?

Men ID yerine abc gonderib 400 gozleyirdim. Amma method-u POST saxlamishdim. Bizde POST yalniz `/tickets` uchundur. Ona gore `POST /tickets/abc` zamani Spring hele abc-ni Long tipine chevirmeden 405 qaytardi. GET sechende ise 400 aldim.

| Ne gonderirem? | Hansi xeta yaranir? | Status |
|---|---|---|
| POST-da priority gondermirem | MethodArgumentNotValidException | 400 |
| JSON-da priority olaraq URGENT yaziram | HttpMessageNotReadableException | 400 |
| URL-de ?priority=URGENT ve ya /tickets/abc yaziram | MethodArgumentTypeMismatchException | 400 |
| Movcud olmayan ID-ni axtariram | TicketNotFoundException | 404 |
| OPEN-dan birbasha CLOSED-a kechirem | InvalidTicketStatusTransitionException | 409 |

Priority gondermeyende Jackson DTO-nu yarada bilir, sonra @NotNull xeta verir. URGENT gonderende Jackson onu enum-a chevire bilmir. Hele validation-a chatmamish xeta yaranir. URL-de gelen parametr ise request body daxilinde olmadigi uchun bashqa exception yaranir.

### Neye gore 422 yerine 409 sechdim?

Men `{"status":"CLOSED"}` gonderirem. Eger ticket OPEN-dirse sorgu redd olunur. Eyni JSON-u hemin ticket IN_PROGRESS olanda gondersem qebul olunur. Demeli neticeni deyishen ticketin hazirki veziyyetidir. Ona gore 409 Conflict sechdim. 422 Unprocessable Content de sintaksisi duzgun olan amma menaca icra oluna bilmeyen sorgu uchun alternativdir.

### ProblemDetail ve GlobalExceptionHandler

Ticket tapilmadigi halda GET, PUT, PATCH ve DELETE metodlarinin her birinde try-catch yaza bilerdim. Eyni kodu tekrarlamamaq uchun @RestControllerAdvice istifade etmishem. @ExceptionHandler ile hansi exception-u hansi metodun qarshilayacagini bildirirem.

TicketResponse-u ozum yazmisham. Xeta uchun de ayrica ErrorResponse yaza bilerdim. Spring-de [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html) esasinda hazir ProblemDetail oldugu uchun ondan istifade etmishem. Status kodu, title umumi bashligi, detail ise konkret sebebi gosterir. Type xetanin novunu, instance ise konkret xeta halini gostere biler.

```json
{
    "status": 400,
    "title": "Validation Failed",
    "detail": "One or more fields are invalid",
    "errors": {
        "priority": "Priority is required",
        "title": "Title is required"
    }
}
```

Burda menim uchun en qarishiq hisse iki dene title olmasi idi. `response.title` ProblemDetail-in bashligidir. `response.errors.title` ise ticketin title field-ine aid xeta mesajidir.

1. `exception.getBindingResult().getFieldErrors()` ile field xetalarinin siyahisini elde edirem.
2. For dovrunde `error.getField()` mene meselen priority, `error.getDefaultMessage()` ise Priority is required qaytarir.
3. Bunlari Map-de key ve value kimi saxlayiram. `putIfAbsent` eyni field uchun ilk mesaji saxlayir.
4. `problem.setProperty("errors", errors)` yazanda dirnaq daxilindeki errors JSON-da gorunen addir. Ikinci errors ise yaratdigim Map-dir.

Gozlenilmez exception zamani `log.error(..., exception)` ile stack trace-i serverde qeyd edirem. Burdan xetanin hansi class ve setirde yarandigini gore bilerem. Cliente ise 500 ve umumi mesaj qaytariram. `instanceof ErrorResponse` yoxlamasini ona gore yazmisham ki Spring-in ozunun teyin etdiyi 405 kimi statuslari sehvlikle 500-e chevirmeyim.

## 7. JUnit ve Postman-da neyi yoxlamisham?

```java
@BeforeEach
void setUp() {
    service = new TicketService(new InMemoryTicketRepository());
}
```

Her testden evvel yeni repository yaradiram ki evvelki testin ticketleri qalmasin. Burda Spring yoxdur amma DI var. Chunki Service-e lazim olan repository-ni kenardan ozum otururem.

`assertEquals` ile gozlediyim ve aldigim neticeni muqayise edirem. `assertThrows` ile ise konkret exception-un atildigini yoxlayiram. Meselen OPEN-dan CLOSED-a kechmek isteyende hem xeta almaliyam, hem de ticket OPEN qalmalidir.

TicketServiceTest daxilinde 8 test var. Yaratma, sehv melumatlar, filterler, update, yeniden achma, sehv kechid, silinmish ID-nin tekrar verilmemesi ve paralel ticket yaradanda ID-lerin ferqli olmasini yoxlamisham. `contextLoads()` ise ayrica Spring context-in achilmasini yoxlayir. Hamisini `sh mvnw test` ile ishe sala bilerem.

### TicketService-i test etmishdim, bes neye gore TicketController uchun de test yazdim?

Tutaq ki men Controller-de sehv edib `ResponseEntity.ok(response)` yazmisham. Ticket yaranacaq? Beli. Service testlerim de kechecek. Bes Postman-da ne gorecem? 201 Created gozlediyim halda 200 OK alacam. Chunki HTTP cavabini Controller-de hazirlayiram.

Bunu her defe Postman-i achmadan yoxlamaq uchun `TicketControllerTest` yazmisham.

```java
@WebMvcTest(TicketController.class)
@Import({TicketService.class, InMemoryTicketRepository.class})
```

`@WebMvcTest` ile TicketController-i test etmek uchun Spring MVC muhiti hazirlanir. Sual yarana biler ki men artiq `@Service` ve `@Repository` yazmisham, bes burda neye gore `@Import` lazimdir?

Bu testde Spring menim Service ve Repository classlarimi avtomatik yuklemir. TicketController-in constructor-u TicketService isteyir. TicketService-in constructor-u da TicketRepository isteyir. Ona gore oz yazdigim TicketService ve InMemoryTicketRepository-ni `@Import` ile test context-ine elave etmishem.

### Bes @Autowired burda mene ne verir?

```java
@Test
void createTicketReturnsCreatedAndLocation(
        @Autowired MockMvc mockMvc) throws Exception {

    mockMvc.perform(post("/tickets")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                        "title": "Internet Problem",
                        "priority": "HIGH"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/tickets/1"))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("OPEN"));
}
```

Men burda `new MockMvc(...)` yazmamisham. Spring test uchun MockMvc bean-ini hazirlayir. `@Autowired` vasitesile hemin bean test metodunun parametrine oturulur. Burda `MockMvc` tipdir, `mockMvc` ise menim verdiyim addir.

Postman-da POST sechib /tickets yazirdim, Body hissesinde JSON sechib melumatlari daxil edirdim, sonra Send duymesine basirdim. Burda `post("/tickets")` ile method ve unvani sechirem. `contentType()` ile formati bildirirem, `content()` ile melumatin ozunu verirem. `perform()` ise hemin sorgunu Spring MVC daxilinde icra edir.

`andExpect()` ile Postman-da Post-response hissesinde etdiyim yoxlamalari apariram. Burda iki dene status var. `status().isCreated()` HTTP cavabinin 201 oldugunu yoxlayir. `jsonPath("$.status")` ise response body daxilinde ticketin statusunu tapir. Yeni ticket yarananda hemin deyer OPEN olmalidir.

Bes Postman-da ID 13 olmushdu, burda neye gore 1 yazmisham? Bu testin oz repository-si var. Teste bashlayanda repository boshdur ve ilk ticketin ID-si 1 olur. Ona gore Location header-inde de `/tickets/1` gozleyirem. Eyni repository ile bashqa test evvelden ticket yaratsa bu ferziyyem sehv ola biler.

### Post-response ne uchun lazimdir?

Pre-request sorgu getmemishden evvel, Post-response ise serverden cavab geldikden sonra ishleyir. Men POST uchun 200 gozlesem amma server 201 qaytarsa ticket yaranacaq, test ise FAIL olacaq. Testin ugursuz olmasi serverde yaradilan ticketi silmir.

```javascript
// Her defe ID-ni el ile yazmamaq uchun yaranan ticketin ID-sini saxlayiram.
pm.collectionVariables.set("ticketId", pm.response.json().id);
```

Ona gore `{{baseUrl}}/tickets/{{ticketId}}` yazanda mene ID-si 13 olan ticket qayitmishdi. 2 nomreli ticketi ayrica axtarmaq istesem `{{baseUrl}}/tickets/2` yaza bilerem.

### Filter testinde neye gore 200 alib 4/5 gordum?

01-ci request OPEN ve HIGH ticket yaradir. 04-cu request hemin ticketi OPEN ve HIGH filteri ile axtarir. 05-ci request priority-ni LOW edir, 07-ci ise statusu IN_PROGRESS edir. Men sonra IN_PROGRESS ve HIGH axtaranda yaratdigim ticket bu iki sherte bir yerde uygun gelmirdi.

Server bosh siyahi qaytarmishdi. `every()` bosh siyahi uchun de true qaytarir. Amma `some()` ile konkret ID-ni axtaranda false aldim. Ona gore testi silmek yerine filteri ve sorgularin ardicilligini duzeltdim.

Collection-da 17 request ve 67 test var. Collection Runner-i 01-den bashladiram. 06 ve 08-de 409 gozleyirem, 409 gelirse test PASS olur. Buna negative testing deyirik. 15-de ticketi silib 204 ve bosh body, 16-da yeniden silib 404, 17-de ise silinmish ticketi axtarib 404 gozleyirem.
