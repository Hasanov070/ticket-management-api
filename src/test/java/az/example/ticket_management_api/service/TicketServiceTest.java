package az.example.ticket_management_api.service;

import az.example.ticket_management_api.dto.TicketResponse;
import az.example.ticket_management_api.exception.InvalidTicketStatusTransitionException;
import az.example.ticket_management_api.exception.TicketNotFoundException;
import az.example.ticket_management_api.repository.InMemoryTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static az.example.ticket_management_api.enums.TicketPriority.*;
import static az.example.ticket_management_api.enums.TicketStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class TicketServiceTest {
    private TicketService service;

    @BeforeEach
    void setUp() {
        // Her test uchun yeni repository yaradiriq ki, evvelki testin biletleri qalmasin.
        service = new TicketService(new InMemoryTicketRepository());
    }

    @Test
    void createTicketTest() {
        TicketResponse ticket = service.createTicket(" Internet ", null, HIGH);
        assertEquals(1L, ticket.id());
        assertEquals("Internet", ticket.title());
        assertEquals("", ticket.description());
        assertEquals(OPEN, ticket.status());
        assertEquals(ticket, service.getTicketById(ticket.id()));
    }

    @Test
    void invalidFieldsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.createTicket(" ", "", HIGH));
        assertThrows(IllegalArgumentException.class, () -> service.createTicket("Test", "", null));
    }

    @Test
    void filterTicketsTest() {
        var first = service.createTicket("Internet", "", HIGH);
        var second = service.createTicket("Printer", "", LOW);
        var third = service.createTicket("PC", "", HIGH);
        var active = service.changeTicketStatus(third.id(), IN_PROGRESS);
        assertEquals(List.of(first, second, active), service.getTickets(null, null));
        assertEquals(List.of(first, second), service.getTickets(OPEN, null));
        assertEquals(List.of(first, active), service.getTickets(null, HIGH));
        assertEquals(List.of(first), service.getTickets(OPEN, HIGH));
        assertTrue(service.getTickets(CLOSED, null).isEmpty());
    }

    @Test
    void updatePreservesStatusAndCreationTime() {
        var created = service.createTicket("PC", "", LOW);
        service.changeTicketStatus(created.id(), IN_PROGRESS);
        var updated = service.updateTicket(created.id(), "Router", "Offline", HIGH);
        assertEquals(created.createdAt(), updated.createdAt());
        assertEquals(IN_PROGRESS, updated.status());
        assertEquals("Router", updated.title());
        assertEquals("Offline", updated.description());
        assertEquals(HIGH, updated.priority());
        assertEquals(updated, service.getTicketById(created.id()));
    }

    @Test
    void reopenTicketTest() {
        var created = service.createTicket("PC", "", HIGH);
        service.changeTicketStatus(created.id(), IN_PROGRESS);
        var closed = service.changeTicketStatus(created.id(), CLOSED);
        // Sonradan status deyishse de ilk cavab OPEN qalmalidir.
        assertEquals(OPEN, created.status());
        assertEquals(CLOSED, closed.status());
        assertEquals(OPEN, service.changeTicketStatus(created.id(), OPEN).status());
    }

    @Test
    void invalidTransitionLeavesTicketUnchanged() {
        var ticket = service.createTicket("PC", "", HIGH);
        assertThrows(InvalidTicketStatusTransitionException.class,
                () -> service.changeTicketStatus(ticket.id(), CLOSED));
        assertThrows(InvalidTicketStatusTransitionException.class,
                () -> service.changeTicketStatus(ticket.id(), OPEN));
        assertEquals(ticket, service.getTicketById(ticket.id()));
    }

    @Test
    void deleteDoesNotReuseIds() {
        var first = service.createTicket("PC", "", HIGH);
        service.createTicket("Printer", "", LOW);
        service.deleteTicket(first.id());
        assertThrows(TicketNotFoundException.class, () -> service.getTicketById(first.id()));
        assertThrows(TicketNotFoundException.class, () -> service.deleteTicket(first.id()));
        assertEquals(3L, service.createTicket("Router", "", HIGH).id());
    }

    @Test
    void parallelCreatesHaveUniqueIds() {
        var ids = IntStream.range(0, 100).parallel()
                .mapToLong(i -> service.createTicket("Ticket " + i, "", HIGH).id());
        assertEquals(100L, ids.distinct().count());
        assertEquals(100, service.getTickets(null, null).size());
    }
}
