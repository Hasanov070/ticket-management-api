package az.example.ticket_management_api.repository;

import az.example.ticket_management_api.entity.Ticket;

import java.util.List;
import java.util.Optional;

// Burda hansi emeliyyatlarin lazim oldugunu yaziriq.
// Map-le nece ishleyeceyimizi implementation bilir.

/*Interface bir muqaviledir, java da interface metodlarin movcud olacagini mueyyen edir
* Implementation ise hemin motedlarin nece ishleciyini yazir.
*
* Hazirda biz melumatlari LinkedHashMap daxilinde saxliyiriq. Bu hissenin davami
* InMemoryTicketRepositoryde olacaq*/
public interface TicketRepository {

    long nextId();
    /*Yeni yaradixlacaq tikcet uchun novbeti ID qaytarir
    * Burda long istifade elemishik chunki metod her defe reqem qaytarmalidir.*/

    void save(Ticket ticket);
    /*Ticket obyektlerini qebul edir ve saxlayir geriye nese qaytarmali
    * olmadigina gore void istifade elemishik*/

    Optional<Ticket> findById(Long id);
    /*bu hissede biletlerin ID ile tapilmasini optional keywordu ile istifade edirik
    * user ID 2 si olan bilet axtararsa onu tapacaq
    * user UD 999u axtararsa ticket tapilmayacaq. Optional ile neticenin movcud ya
    * bosh ola bileceyini gosteren Java class dir.*/

    List<Ticket> findAll();
    /*Butun tickletleri list formasinda qaytarir. Niye List<TicketResponse> qaytarmiriq?
    * chunki repository entity ile isheleyir. DTO ya chevrilme service daxilinde
    * TicketMapperde bash verir.*/

    boolean deleteById(Long id);
     /*Ticketi ID ye esasen silir*/
}
