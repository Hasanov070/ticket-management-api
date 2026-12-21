# Ticket Management API • 3 günlük iş planı

Gündə 7 saat aktiv iş nəzərdə tutulub. Yeni tapşırıq əsasdır. Əvvəlki review şərti qüvvədədirsə, review-a qədər nəzəriyyəni və dizaynı hazırla. Konsol reposunu dəyişmə.

![Sorğunun keçdiyi qatlar](ticket-architecture.svg)

## Gün 1 • Layihə və biznes qaydaları — 7 saat

- [ ] **45 dəq.** Mövcud pom.xml-də Java 21, Spring Web MVC və Validation var. Initializr-ı təkrarlama. IntelliJ importunda ProjectUtils çıxırsa Maven 3.10.2 seç və reload et. Terminalda wrapper üçün `sh mvnw test` yoxla. Qovluqda .git yoxdur. GitHub-da yeni repo artıq varsa onu klonlayıb faylları tutuşdur. Yoxdursa boş ticket-management-api reposu yarat və burada `git init -b main` et. .idea və target commit-ə düşməsin.
- [ ] **1 saat.** Aşağıdakı HTTP qeydlərini öz nümunələrinlə NOTES.md-yə yaz. Commit — `docs: explain HTTP and REST using ticket examples`.
- [ ] **1 saat 15 dəq.** Köhnə az.example.tickets paketindən Ticket, TicketPriority, TicketStatus və TicketNotFoundException köçür. Package və import-ları düzəlt. Main, SampleTickets, Scanner və TicketMenu lazım deyil. Commit — `refactor: port ticket rules and enums from console app`.
- [ ] **1 saat 30 dəq.** Repository interface və implementation yaz. Commit — `feat: store tickets in memory and generate sequential IDs`.
- [ ] **2 saat 30 dəq.** Service-i repository ilə işlə, ilkin JUnit testlərini keçir. Commit — `feat: implement ticket operations and combined filters`.

**Günün yoxlaması** — Spring açmadan iki ticket yarat. ID-lər 1 və 2, statuslar OPEN olsun. Birincini sil, üçüncü ID 3 olsun. OPEN → CLOSED rədd edilsin.

### Hansı kod harada olacaq?

Bütün paketlər src/main/java/az/example/ticket_management_api/ altında, TicketManagementApiApplication ilə eyni kökdən başlayır.

| Fayl | Yazacağın iş |
|---|---|
| entity/Ticket.java | final id və createdAt saxla. Constructor title-ı trim edir, null description boş sətir olur, status OPEN olur. updateTicket yalnız title, description, priority dəyişir. changeTicketStatus keçidi yoxlayır. |
| enums/TicketPriority.java və TicketStatus.java | LOW, MEDIUM, HIGH və OPEN, IN_PROGRESS, CLOSED. |
| repository/TicketRepository.java | long nextId(), void save(Ticket ticket), Optional<Ticket> findById(Long id), List<Ticket> findAll(), boolean deleteById(Long id). |
| repository/InMemoryTicketRepository.java | @Repository. private final LinkedHashMap<Long, Ticket>, private long sequence. nextId üçün ++sequence. findAll üçün new ArrayList<>(tickets.values()). delete üçün remove(id) != null. |
| service/TicketService.java | @Service. private final TicketRepository repository. Constructor interface qəbul edir. createTicket, getTickets, getTicketById, updateTicket, changeTicketStatus, deleteTicket. Tapılmayan ID üçün orElseThrow və ya delete nəticəsi false olduqda TicketNotFoundException. |
| controller/TicketController.java | @RestController, @RequestMapping("/tickets"). private final TicketService service. Constructor ilə al. HTTP statusu və Location burada qurulur. |
| dto/ | Aşağıdakı dörd record. |
| mapper/TicketMapper.java | toResponse(Ticket ticket) getter-ləri oxuyur. Create zamanı service ID alır və constructor-a request sahələrini verir. PUT zamanı mövcud obyektin updateTicket metodunu çağırır. |
| exception/ | TicketNotFoundException, InvalidTicketStatusTransitionException və GlobalExceptionHandler. Yeni keçid exception-u IllegalStateException-dan törət ki, başqa proqram xətaları səhvən 409 olmasın. |

**Paralel sorğular.** Bu kiçik layihədə bir singleton service bütün repository əməliyyatlarının yeganə giriş nöqtəsi olsun. Oxuma və yazma daxil bütün public əməliyyatları eyni service monitorunda synchronized et. ID alma, yaratma, saxlama və cavab record-unu hazırlama kilid daxilində bitir. Dəyişən Ticket referansını kənara çıxarma. Birinci gün ara testləri DTO əlavə ediləndə uyğunlaşdır. Bu seçim köhnə əlavə olunma sırasını qoruyur, lakin sorğuları növbə ilə icra edir. Repository ayrıca çağırılsa bu zəmanət itir. LinkedHashMap özü thread-safe deyil. ConcurrentHashMap və AtomicLong alternativdir, lakin mutable Ticket üçün oxu–yoxla–dəyiş əməliyyatını ayrıca qorumaq lazımdır. size()+1 silmədən sonra eyni ID-ni verə bilər.

## Gün 2 • HTTP, DTO və xəta cavabları — 7 saat

- [ ] **1 saat 15 dəq.** Əvvəlcə müqavilələri yaz ki, müvəqqəti entity endpoint-ləri yaratmayasan. Commit — `feat: add ticket request and response records with manual mapping`.
- [ ] **2 saat 30 dəq.** Aşağıdakı cədvəllə controller yaz. Əvvəl POST və GET, sonra filter, PUT, PATCH, DELETE. Commit — `feat: expose ticket CRUD and status endpoints`.
- [ ] **2 saat.** Validation və exception handler əlavə et. Commit — `feat: return consistent problem details for ticket errors`.
- [ ] **1 saat 15 dəq.** `sh mvnw spring-boot:run` ilə başlat. Postman-da hər sətri yoxla və request-ləri saxla.

| Record | Sahələr |
|---|---|
| CreateTicketRequest və UpdateTicketRequest | @NotBlank @Size(max=120) String title, String description, @NotNull TicketPriority priority |
| ChangeStatusRequest | @NotNull TicketStatus status |
| TicketResponse | Long id, String title, String description, TicketPriority priority, TicketStatus status, LocalDateTime createdAt |

Record qısa məlumat daşıyıcısıdır. title() kimi accessor verir. Ayrı create və update tipləri sonradan fərqli qaydalar əlavə etməyi asanlaşdırır. Entity-nin dəyişən vəziyyəti və daxili sahələri API müqaviləsinə çıxmır. Jackson constructor parametrlərini uyğunlaşdıra bilməsə və ya ID verilməsə, köhnə Ticket constructor-u ilə birbaşa JSON oxuma uğursuz ola bilər. Create və PUT zamanı id və status kimi naməlum sahələrə görə 400 qaytarmağı seç. Jackson-da FAIL_ON_UNKNOWN_PROPERTIES aktiv et və testlə təsdiqlə. Təkcə DTO yazmaq əlavə sahələrin rədd olunmasına zəmanət vermir.

| HTTP | Service və uğurlu cavab | Mənfi ssenari |
|---|---|---|
| GET /tickets | getTickets(null,null) → 200, boşdursa [] | Yanlış filter ilə 400 |
| GET /tickets?status=OPEN&priority=HIGH | getTickets(status,priority) → 200 | priority=URGENT → 400 |
| GET /tickets/{id} | getTicketById → 200 | silinmiş ID → 404 |
| POST /tickets | createTicket → 201, Location: /tickets/1 və body | boş title → 400 |
| PUT /tickets/{id} | updateTicket → 200 | priority yoxdur → 400, ID yoxdur → 404 |
| PATCH /tickets/{id}/status | changeTicketStatus → 200 | təkrar və ya qadağan keçid → 409 |
| DELETE /tickets/{id} | deleteTicket → 204, body yoxdur | təkrar silmə → 404 |

Hər iki @RequestParam(required=false) olsun. Hər filtr üçün parametr null-dursa hamısını burax, əks halda uyğun enum-u seç. İki şərti AND ilə birləşdir. PUT statusu saxlayır. CLOSED ticket-i redaktə etmək onu açmır. Yalnız PATCH ilə CLOSED → OPEN mümkündür.

### Bir sorğunu əvvəldən sona izlə

POST /tickets üçün Content-Type application/json göndər.

```json
{"title":"Internet işləmir","description":"Router sönür","priority":"HIGH"}
```

1. Jackson JSON-u CreateTicketRequest-ə çevirir. @Valid sahələri yoxlayır.
2. Controller service.createTicket(request) çağırır. Service repository.nextId() alır.
3. new Ticket(...) OPEN və createdAt təyin edir. Repository save ilə saxlayır.
4. Mapper TicketResponse yaradır. Controller ResponseEntity.created(location).body(response) qaytarır. Jackson body-ni JSON-a çevirir.
5. Həmin ID ilə PATCH body-si {"status":"CLOSED"} olarsa entity keçidi rədd edir. Handler 409 verir. GET ilə statusun OPEN qaldığını yoxla.

**Xəta formatı.** @RestControllerAdvice daxilində ResponseEntityExceptionHandler-dən istifadə et. ProblemDetail üçün type, title, status, detail, instance saxla. Validation zamanı errors sahəsinə field və message siyahısı əlavə et. Səhv JSON, enum, query və path çevrilmələrini 400 kimi yoxla. Mövcud vəziyyətlə ziddiyyət üçün 409 seçilir. 422 semantik cəhətdən işlənməyən məlumat üçün alternativdir. Gözlənilməz exception-u serverdə log et, 500 cavabına stack trace və daxili mesaj yazma. Entity yoxlamalarını saxla, çünki service HTTP olmadan da çağırıla bilər. 120 simvolu biznes limiti kimi qəbul edirsənsə constructor və update-də də eyni limiti yoxla.

## Gün 3 • Test, sənədləşmə və təhvil — 7 saat

- [ ] **2 saat.** Hər @BeforeEach-də `new TicketService(new InMemoryTicketRepository())` yarat. Köhnə 13 testdən create, update, delete, status, not-found, iki filter, blank/null, invalid transition, reopen və insertion order testlərini saxla. Sabit 1001 əvəzinə yaradılan cavabın id() dəyərini götür. DuplicateTicketTest əvəzinə unikal ID və silinmiş ID-nin təkrar verilməməsini yoxla. InvalidId testini entity testinə keçir. Hər iki filtrin birlikdə işləməsi, təkrar status və paralel create üçün test əlavə et.
- [ ] **1 saat 30 dəq.** Postman collection-u tamamla. baseUrl = http://localhost:8080. POST-dan sonra `pm.collectionVariables.set("ticketId", pm.response.json().id);` yaz. Sonrakı URL-lər {{baseUrl}}/tickets/{{ticketId}} olsun. Hər request-də gözlənilən kodu ayrıca yaz, məsələn `pm.test("Created", () => pm.response.to.have.status(201));`. POST üçün Location və OPEN, DELETE üçün boş body də yoxla.
- [ ] **45 dəq.** Collection Runner ardıcıllığı — create, list, filter, get, put, qadağan PATCH, uğurlu PATCH, təkrar PATCH, boş title, yanlış enum, delete, təkrar delete, get 404. İkinci dəfə də işə sal. postman/ticket-management-api.postman_collection.json kimi export et. Commit — `test: cover ticket lifecycle and HTTP failures`.
- [ ] **45 dəq.** Bonus @WebMvcTest(TicketController.class) ilə POST üçün 201 və Location yoxla. Vaxt çatmasa məcburi testləri önə çək.
- [ ] **1 saat.** README.md-də məqsəd, Java 21, işə salma, test, endpoint cədvəli, real request və response nümunələri, restart zamanı məlumat itkisi və collection importunu yaz. NOTES.md-ni öz sözlərinlə tamamla. doc/questions.md əvvəlki qeydlərdir, saxla.
- [ ] **1 saat.** `sh mvnw clean test`, Postman Runner və `git status` yoxla. Commit — `docs: add API examples and explain design decisions`. Yeni remote ünvanını yoxla, push et, GitHub-da README, NOTES və collection-u aç. Demo üçün bir ticket yarat, 409 göstər, düzgün keçidi et və sil.

## NOTES.md üçün qısa izahlar

- **HTTP** — request-də method əməliyyatı, URL ünvanı, header format kimi əlavə məlumatı, body isə göndərilən məlumatı göstərir. Response status code, header və lazım gəldikdə body daşıyır.
- **Idempotent** — eyni sorğunu təkrarlayanda serverdə nəzərdə tutulan son təsir dəyişmir. GET oxuyur, PUT redaktəyə açıq sahələrin tam dəstini əvəz edir, DELETE silir. Üçü də idempotentdir. İkinci DELETE 404 versə də resurs silinmiş qalır. POST hər dəfə yeni ticket yarada bilər. PATCH qismən dəyişir və ümumi halda idempotentliyə zəmanət vermir.
- **Status** — 2xx uğur, 4xx sorğu və ya resursla bağlı problem, 5xx server xətasıdır. 200 nəticə, 201 yeni resurs, 204 uğurlu boş cavab, 400 səhv giriş, 404 tapılmadı, 409 vəziyyətlə ziddiyyət, 500 gözlənilməz server xətasıdır.
- **REST** — ticket ayrıca ünvanı olan resursdur. /tickets/7 resursu göstərir, GET və DELETE həmin ünvanda fərqli əməliyyat aparır. Query parametrlər siyahını süzmək üçün əlverişlidir.
- **JSON** — mətn formatıdır. Jackson-un Java obyektini JSON-a çevirməsi serialization, əks istiqamət deserialization adlanır.
- **IoC və DI** — Spring ApplicationContext @Repository, @Service və @RestController class-larını tapır, obyektləri yaradıb constructor-lara ötürür. Tək constructor üçün @Autowired lazım deyil. @Service silinsə və alternativ bean qeydiyyatı olmasa controller yaradıla bilməz. Testdə asılılığı özün ötürəndə də DI tətbiq edirsən.
- **Köhnə duplicate ID sualı** — əvvəlki variantda tutulmayan DuplicateTicketException adətən 500 verərdi, uyğun cavab 409 olardı. Yeni API server ID-si yaradır. Client-in id göndərməsi seçdiyimiz sərt JSON qaydasına görə 400 verir. Eyni məzmunla iki normal POST iki fərqli ticket yaradır.
