package az.example.ticket_management_api.repository;

import az.example.ticket_management_api.entity.Ticket;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    // LinkedHashMap biletleri elave etdiyimiz sirada qaytarir.
    private final Map<Long, Ticket> tickets = new LinkedHashMap<>();
    private long sequence = 0;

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
        return new ArrayList<>(tickets.values());
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        // Map-de null saxlamadigimiz uchun null netice ID-nin tapilmadigini gosterir.
        return tickets.remove(id) != null;
    }
}
