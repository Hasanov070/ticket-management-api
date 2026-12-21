package az.example.ticket_management_api.service;

import az.example.ticket_management_api.dto.TicketResponse;
import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;
import az.example.ticket_management_api.enums.TicketStatus;
import az.example.ticket_management_api.exception.TicketNotFoundException;
import az.example.ticket_management_api.mapper.TicketMapper;
import az.example.ticket_management_api.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TicketService {
    /* Evvel Map-i burda saxlayirdiq. Indi mene bileti harda saxladigimizdan
     * chox, onu nece tapa ve yadda saxlaya bileceyim lazimdir.
     * Ona gore field-in tipi TicketRepository interface-idir.
     * final bu referansi deyishmeye qoymur, amma save ve delete ede bilirik.
     */
    private final TicketRepository ticketRepository;

    // Spring bu constructor-a InMemoryTicketRepository obyektini verir.
    // Testde ise hemin obyekti ozumuz veririk. Her iki halda bu constructor injection-dir.
    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /* Repository-de synchronized varsa burda niye yeniden yaziriq?
     * findById bitende repository-nin kilidi achilir, amma tapdigimiz Ticket hele ortaqdir.
     * Eyni service uzerinden gelen sorgularda tapmaq, deyishmek ve cavabi
     * hazirlamaq bir yerde qorunsun deye oxuma metodlarini da eyni kilidle qoruyuruq.
     */

    /*Bizde service de neye gore servislerimizde synchornized var?
    * Bunun esas sebebi repositoryden ticket elde etdikden sonra biz onun uzerinde emeliyyatlar apaririq
    * her emeliyat bir emeliyyat olaraq ishlemlidi. Bu yanashma bizim lahiyemiz uchun kichik ve sadedi.
    * Sadece olaraq eyni singleton service uzerinde emeliyyatlar novbe ile yerine yetirildiyinden
    * performans mehdudiuyyeti yaranir.*/

    public synchronized TicketResponse createTicket(
            String title, String description, TicketPriority priority) {
        long id = ticketRepository.nextId();
        // OPEN statusunu ve yaranma vaxtini Ticket constructor-u teyin edir.
        Ticket ticket = new Ticket(id, title, description, priority);
        ticketRepository.save(ticket);
        return TicketMapper.toResponse(ticket);
    }

    public synchronized TicketResponse getTicketById(Long id) {
        return TicketMapper.toResponse(findTicketOrThrow(id));
    }

    public synchronized List<TicketResponse> getTickets(TicketStatus status, TicketPriority priority) {
        List<TicketResponse> result = new ArrayList<>();
        for (Ticket ticket : ticketRepository.findAll()) {

            // Meselen, tekce HIGH gonderilibse status null olur ve butun statuslar kechir.
            boolean matchesStatus = status == null || ticket.getStatus() == status;

            boolean matchesPriority = priority == null || ticket.getPriority() == priority;

            if (matchesStatus && matchesPriority) {
                result.add(TicketMapper.toResponse(ticket));
            }
        }
        return result;
    }

    public synchronized TicketResponse updateTicket(
            Long id, String title, String description, TicketPriority priority) {
        Ticket ticket = findTicketOrThrow(id);
        // Yeni Ticket yaratsaq createdAt ve status yeniden teyin olunar.
        ticket.updateTicket(title, description, priority);
        ticketRepository.save(ticket);
        return TicketMapper.toResponse(ticket);
    }

    public synchronized TicketResponse changeTicketStatus(Long id, TicketStatus newStatus) {
        Ticket ticket = findTicketOrThrow(id);
        // Hansi kechide icaze verildiyini Ticket oz daxilinde yoxlayir.
        ticket.changeTicketStatus(newStatus);
        ticketRepository.save(ticket);
        return TicketMapper.toResponse(ticket);
    }

    public synchronized void deleteTicket(Long id) {
        // remove-un neticesi bize kifayet edir, evvelceden ID-ni axtarmiriq.
        if (!ticketRepository.deleteById(id)) {
            throw new TicketNotFoundException(id);
        }
    }

    // Bu private metod Ticket qaytarir ki, service onu deyishe bilsin.
    // Service-den kenara ise yalniz TicketResponse chixir.
    private Ticket findTicketOrThrow(Long id) {
        Optional<Ticket> result =
                ticketRepository.findById(id);

        if (result.isEmpty()) {
            throw new TicketNotFoundException(id);
        }

        return result.get();
    }
}
