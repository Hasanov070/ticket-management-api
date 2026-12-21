package az.example.ticket_management_api.repository;

import az.example.ticket_management_api.entity.Ticket;

import java.util.List;
import java.util.Optional;

// Burda hansi emeliyyatlarin lazim oldugunu yaziriq. Map-le nece ishleyeceyimizi implementation bilir.
public interface TicketRepository {
    long nextId();

    void save(Ticket ticket);

    Optional<Ticket> findById(Long id);

    List<Ticket> findAll();

    boolean deleteById(Long id);
}
