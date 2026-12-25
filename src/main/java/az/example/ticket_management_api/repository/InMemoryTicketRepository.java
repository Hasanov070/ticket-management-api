package az.example.ticket_management_api.repository;

import az.example.ticket_management_api.entity.Ticket;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/*Spring e bildirir ki, bu class melumatlarin saxlanilmasi ve elde edilmesi uchun nezerde tutulub
* @Reposiotry ozu @Component annotation nun xususi formasidir.
* Spring Component Scan zamani bu classi tapir ve bean kimi qeydiyyata alir
*
* @Repositorni silsek ne olar Service daxilinde olan constructor varsa
* Spring TicketRepository implemantationu tapa bilmeyecek tedbiq bashladiqda dependency xetasi alacaq.*/
@Repository
public class InMemoryTicketRepository implements TicketRepository {
    // LinkedHashMap biletleri elave etdiyimiz sirada qaytarir.
    /*Niye final Map daxilinde deyishilik ede bilirik?
    * final burada reference in deyishdirilmesin qarshisini alir
    * obyetkin daxilinde ki melumatlari deyishdire bilerik*/

    private final Map<Long, Ticket> tickets = new LinkedHashMap<>();
    private long sequence = 0;

//    @Override compiler bildirirki, bu metod interface parent classda mueyyen edilmish metodu implement edir.
    @Override
    public synchronized long nextId() {
        // Sual yarana bilerki neye gore ticket.size() + 1 istifade etmedik
        // 1 ve 2-den 1-i silsek size()+1 yeniden 2 verer. Saygac ise 3 verir.
        return ++sequence;
    }

    /*Sual yarana bilerki biz neye gore synchornized istifade edirik?
    * Kphne consolde da yanliz bir istifadechi ishleri gore bilirdi. Amma burda bir neche istidachi
    * eyni zamanda ishleye biler. Bizde service ve repository default olaraq singleton bean dir.
    * Bildiyimiz kimi eyni ApplicationContext daxilinde hemin beanlerin instancleri muxterlif
    * sorgular terefinden paylashilir. Buda race condition yeni iki thread in melumatlari bir birine
    * yazaraq deyishe bileciyini buda yanlish melumatlarin qeyd olunmasina sebeb ola biler.*/

    @Override
    public synchronized void save(Ticket ticket) {

        /*put() nece ishleyir? Key movcud deilse yeni melumat elave edilir
        * Key movcuddursa evvelki valueni evez edir
        * Key movcud deyilse yeni melumat elave edir.*/
        tickets.put(ticket.getId(), ticket);
    }

    @Override
    public synchronized Optional<Ticket> findById(Long id) {
        // Map-de ID yoxdursa null gelir. ofNullable bunu Optional.empty()-ye chevirir.
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public synchronized List<Ticket> findAll() {
        // Siyahi yenidir, amma ichindeki Ticket referanslari eynidir (shallow copy)
        // Biz burda yeni Ticket obyektleri yaratmiriq iki ferqli collection eyni ticket obyektlerine
        // reference saxlayir.
        return new ArrayList<>(tickets.values());
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        // Map-de null saxlamadigimiz uchun null netice ID-nin tapilmadigini gosterir.
        return tickets.remove(id) != null;
    }

    /*Uzun formada olsa
    * Ticket removedTicket = tickets.remove(id);

    if (removedTicket != null) {
    return true;
    }

    return false;*/
}
