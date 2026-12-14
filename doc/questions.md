## 1. CLOSED ticket-in title və priority-sini dəyişmək olar (yoxladım, xəta vermir). Bu biznes baxımından düzgündürmü? Qərarını əsaslandır.

Tutaq ki, 1001 nomreli Internet ishlemir bileti low  priority ile achilib. Texniki problem hell olunub ve bilet CLOSED qeyd olunub. Sabahsi gun ama yene hemin problem yene devam edir. Bileti prioritysin HIGH etsek amma status CLOSED qalacaq ve texnik bunu gormeye biler.

Simple-Ticket-Management reposunda ise updateTicket() bashligi ve prioriteti yoxlayir ama biletin statusuna baxmir. Buda o demekdirki, bagli bileti yeniden achmaq olar. Men kechmish lahiyede dushunurem ki, adi yenilemenden evvel sual verilsin ondan sonra davam edilsin.

## 2. Ticket-lər LinkedHashMap-də onsuz da yaradılma sırası ilə saxlanılır. Elə isə getTicketsSortedByCreatedAt nə vaxt fərqli nəticə verə bilər? Bu metod lazımdırmı?

Hazirda bizim sistemde bileti yaradib derhal Map e qoydgumuz uchun neticeler adeten eynidir. Menyuda yaranma tarixine gore sirala sechimi varsa saxlayardim. Gelecekde bizde biletler qarishiq yuklense yeniden zamana gore sort ede bilek.

## 3. deleteTicket əvvəl getTicketById, sonra remove çağırır, yəni map-də iki dəfə axtarış olur. Map.remove() nə qaytarır? Bunu bir axtarışla necə edərdin?

Bizde flow ya esasen getTicketById(id) chagiranda Mapden sorushuruq ki bu ID varmi sorusuhrsan. Ardinca remove(id) chagiranda Mapdan chixarir.

bunu biz istesek bir bashada ede bilerdik. Iki defe yoxlmaaga ehtiyac qalmadan.

```java
public void deleteTicket(Long id) {
    Ticket removedTicket = tickets.remove(id);

    if (removedTicket == null) {
        throw new TicketNotFoundException(id);
    }
}
```

Neticede evvelki getTicketById() bileti yoxlamag uchun Map e muraciet edir, remove() ise silmek uchun eyni achari yeniden tapir. Qisa yol olaraq remove(id) chagirmaq olardi. Bizim Mapda null bilet saxlamadigina gore netice null olsa bele, ID Tapilmayib ve TicketNotFoundException gondere bilerik.

## 4. Hazırda ID-ni istifadəçi özü daxil edir. Real sistemdə ID-ni kim verməlidir? Spring Boot-a keçəndə bu sual yenidən qarşımıza çıxacaq.

Bizim evvelki sistemde iki istifadechi eyni anda bilet achir ve her ikisi 1001 yazir. Her ikisinin problemi ayridir. Ama IDleri eyni oldugun dan bizim teyin elediyimiz biri duplicate ID xetasi alir.

REST versiyasada ise bir basha backend SPRING title, description ve priority gondersin. Server IDni yaratsin ve cavabda qaytarsin. Meselen bele dushunek biletin IDsi 44 olsa istifachi GET istifade edere /tickets/44 ile tapa biler.

Men onceki Event Managament reposunda versiyada AtomicLong saygacindan istifade edirik incrementAndGet() metodu istifade ede bilerdik. Sadece novbeti melhelelerde @Entity annotationdan istifade ederek yarada bilirik.

## Novbeti addimlar

### Hazırda Main-də new TicketService() və new TicketMenu(ticketService) yazırsan. Spring-də bu iki sətrin işini kim görəcək?

```java
TicketService ticketService = new TicketService(); // Servisi yarat
TicketMenu menu = new TicketMenu(ticketService);   // Menyunu yarat və servisi ona ver
```

Biz REST lahyiesinde menyununu yerini HTTP sorgulari qebul eden TicketController tutur. TicketService ve TicketController Springde bean kimi qeyd olunanda Spring container yaradir ve controller constructoruna uygun servisi oturur.

## 5. TicketMenu artıq constructor injection istifadə edir. Bunun Spring-dəki constructor injection-dan fərqi nədir?

Constructor injection sade dilde menyu ishlemek uchun servise ehtiyac duyur ve onu yaradildigi anda hazir shekilde alir.

Her iki halda sinif oz asilligiini consturtor vasitesi ile alir. Bizde TicketMenu ishlemesi uchun servis lazimdir. Ona gore de constructor-da TicketServisi qebul edir.

Esas ferq bundan ibaretdirki, konsolda constructoru sen chagirirsan springde bean yaradarken constructor u container chagrir ve parameter e uygun bean verir.

Yeni bele deye bilerik ki, REST lahiyede TicketMenu yerine TicketController HTTP sorgularini qebul edir. Controllerde servisi contructor da alir. Bu defe ama serevisi yaratmaq ve constructor a oturmek ishini Spring Cointiner gorur.
Buna gorede servis ve controller Spring terefinden idare olunan obyektler bean kimi qeyd olunur.

Oz basha dushuduyum shekilde izah elesem onceki projectde Main evvel TicketService i yaradir, sonra onu menyunun constructoruna verir. Spring layihesinde controller de servisi constructrodan alir. Bu defe servisi hazirlayib oturen Spring container olur. Servis mecburi oldugu uchun onu constructorda gosterirem ki controller yranan anda ishlemesi uchun lazim olan obyekt hazir olsun.

## 6. TicketService singleton bean olsa, içindəki LinkedHashMap-in bütün HTTP sorğuları üçün ortaq olmasının nəticəsi nədir? (İpucu: eyni anda gələn iki sorğu.)

TicketService singleton bean olsa Spring hemin container de servis uchun bir obyekt yaradir. Request A ve request B eyni anda gelse ikiside hemin servis obyetkinden onun ichindeki LinkedHashMapden istifade ede biler.

```mermaid
flowchart LR
    A["HTTP sorğusu A"] --> S["Bir TicketService obyekti"]
    B["HTTP sorğusu B"] --> S
    S --> M["Ortaq LinkedHashMap"]
```

Burda problem nece yaranir izah edek biz konsolda yazdigimiz ID yoxlmasini REST e kochurmushuk. Yeni bilet yaradanda birinci ID ye baxiriq, yoxdusa bileti yaradiriq.

```java
if (tickets.containsKey(id)) {
    throw new DuplicateTicketException(id);
}

tickets.put(id, ticket);
```

| Addım | Sorğu A | Sorğu B |
|---|---|---|
| 1 | `containsKey(1001)` → `false`. Əlavə etməyə hazırlaşır. | |
| 2 | | `containsKey(1001)` → `false`. O da əlavə etməyə hazırlaşır. |
| 3 | `1001` ID-si ilə **«İnternet işləmir»** biletini saxlayır. | |
| 4 | | Eyni ID ilə **«Printer işləmir»** biletini yazır və A-nın biletini əvəz edə bilər. |

Ikinci addimda B duzgun cavab almishdi dogurdanda 1001 ID yox idi. Problem ondadirki, B yoxlmani bitirendne osnra yazmaga bashlayana qeder bilet A mapi deyishir. her iki request sorgudan kechir. O biri bilet digerinin ustune yazir. Bizde buna race condition deyirik.

Sual yarana bilerki biz bunu nece hell ede bilerik, saxlama uchun ConcurrentHashMap istifade ede bilerik.

### putIfAbsent neyi hell edir?

dushunekki iki request var 10010 nomreli yere ferqli bilet qoymaq istyeir. containsKey() ve put() ayri yazilanda bele ola biler

| Addım | Sorğu A | Sorğu B |
|---|---|---|
| 1 | Baxır: `1001` boşdur. | |
| 2 | | Baxır: `1001` hələ də boşdur. |
| 3 | Öz biletini `1001`-ə qoyur. | |
| 4 | | Əvvəlki yoxlamasına güvənib öz biletini qoyur. A-nın bileti əvəz olunur. |

Burda ConcurrentHashMapda putIfAbsent() ile map e gosterish verirsen ki 1001 boshdursa biletimi ora qoy. Map hemin achar uchun yoxlamani ve elave etmeni bir emeliyyat kimi yerine yetirir atomik sozunun menais budu

```java
Ticket existingTicket = tickets.putIfAbsent(id, newTicket);

if (existingTicket != null) {
    throw new DuplicateTicketException(id);
}
```

A birinci gelirse map onun biletini elave edir ve null qaytarir. null burda evvel hemin bilet olmadigini bildirir.
B sonra gelirse Map a nin movcud biletini qaytarir. existingTicket artiq null deil ona gorede B uchun exception atilir.

AtomicLong ise ID vermek uchundur. Eyni saygacdan istifade eden iki yeni sorgu meselen 1001 ve 1002 olur ve yeni biletlerin eyni nomreni sechmesi problemi aradan qaldirir.

Bu hisselere daha etrafli bir de yene qyaidacam
14.12.26

