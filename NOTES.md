# Ticket Management API — Mərhələ 1

## HTTP sorğusu və cavabı

`POST /tickets` sorğusunda POST əməliyyatı, /tickets isə URL-in resursu göstərən hissəsidir. Content-Type başlığı body-nin formatını bildirir. Məsələn, application/json göndərirəmsə, body-də `{"title":"Router işləmir","priority":"HIGH"}` yaza bilərəm.

Uğurlu cavabda 201 statusu yaradılmanı təsdiqləyir. Location başlığı yeni ticket-in ünvanını, məsələn, /tickets/1 göstərir. Cavabın body hissəsində serverin yaratdığı ID və OPEN statusu da görünür.

## HTTP metodları və idempotency

Eyni sorğunu təkrar göndərdikdə serverdə nəzərdə tutulan son təsir dəyişmirsə, əməliyyat idempotentdir.

| Metod | Layihədə istifadəsi | İdempotentdir? |
|---|---|---|
| GET | Ticket-i oxuyur | Bəli |
| POST | Hər sorğuda yeni ID ilə ticket yaradır | Bu API-də xeyr |
| PUT | Redaktə olunan sahələrin tam dəstini yeniləyir | Bəli |
| PATCH | Yalnız statusu dəyişir | Ümumi zəmanət yoxdur |
| DELETE | Ticket-i silir | Bəli |

Birinci DELETE 204, ikincisi 404 qaytara bilər. Hər iki halda ticket silinmiş qalır. Eyni statusu təkrar təyin etmək də bizdə vəziyyəti dəyişmir, amma ikinci PATCH üçün 409 gözləyirik.

## Status kodları

- **2xx** uğurlu nəticədir. GET üçün 200, yaradılma üçün 201, cavab gövdəsi olmayan uğurlu silmə üçün 204 seçirik.
- **4xx** sorğu və ya resursla bağlı problemi göstərir. Boş başlıq 400, mövcud olmayan ID 404, OPEN-dan birbaşa CLOSED-a keçid 409 verir.
- **5xx** server xətasıdır. Gözlənilməz xəta üçün 500 qaytarılır.

Boş kolleksiya üçün GET /tickets cavabı 200 və [] olur. Tək ticket axtaranda isə həmin ID tapılmasa 404 gözləyirik.

## REST və JSON

Ticket ünvanla müraciət etdiyimiz resursdur. /tickets/7 hansı ticket-i seçdiyimizi göstərir. GET onu oxuyur, DELETE silir. Buna görə URL-də getTicketById yazmağa ehtiyac qalmır. Siyahını süzmək üçün /tickets?status=OPEN&priority=HIGH istifadə edirik.

JSON məlumatı mətn şəklində ötürür. Spring MVC-də Jackson gələn JSON-dan CreateTicketRequest yaradır (deserialization). Mapper Ticket-dən TicketResponse hazırlayır. Jackson cavab obyektini JSON-a çevirir (serialization).

## Mərhələ 2 — Repository və ID

Ticket hər müraciət üçün ayrıca yaradılan Java obyektidir. Eyni repository bean-i isə tətbiq işlədiyi müddətdə müxtəlif sorğulara xidmət edir. Service constructor-da TicketRepository interface-ini qəbul edəcək. Spring @Repository ilə işarələnmiş InMemoryTicketRepository obyektini ötürəcək.

ID üçün ++sequence seçdim. 1 və 2 yaradıldıqdan sonra 1-i silsəm, size() + 1 yenidən 2 verərdi. Sayğac 3 verir. Restart zamanı yaddaş və sayğac sıfırlanır. ID ayrıldıqdan sonra yaratma uğursuz olsa, nömrələr arasında boşluq qala bilər.

LinkedHashMap əlavə olunma sırasını qoruyur. Paralel giriş üçün metodları synchronized etdim. Eyni repository obyektində eyni anda yalnız bir thread həmin metodlardan birini icra edə bilir. ConcurrentHashMap və AtomicLong alternativdir, lakin əlavə olunma sırasını ayrıca təmin etmək lazım gələrdi.

findAll yeni siyahı qaytarır, içindəki Ticket obyektləri isə ortaqdır (shallow copy). Repository kilidi metoddan qayıdandan sonra həmin obyektləri qorumur. Növbəti addımda singleton service daxilində oxuma, dəyişmə və cavabın hazırlanmasını eyni kilidlə qorumaq lazımdır.

## TicketService və constructor injection

Spring @Service ilə işarələnmiş TicketService obyektini yaradır və constructor-a TicketRepository-ni implement edən bean-i ötürür. @Service silinsə və başqa qeydiyyat olmasa, TicketService tələb edən controller yaradıla bilməz. Testdə eyni asılılığı özüm ötürürəm.

Service-in public metodları eyni instance üzərində synchronized işləyir. TicketMapper kilid açılmadan əvvəl TicketResponse yaradır. Beləliklə, sonrakı status dəyişikliyi əvvəlki cavabı dəyişmir. Bu sadə həll eyni vaxtda bir əməliyyata imkan verir. Bütün dəyişikliklər həmin singleton service-dən keçməlidir.
