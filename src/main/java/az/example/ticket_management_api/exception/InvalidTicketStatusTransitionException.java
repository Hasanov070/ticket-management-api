package az.example.ticket_management_api.exception;

import az.example.ticket_management_api.enums.TicketStatus;

public class InvalidTicketStatusTransitionException extends IllegalStateException {
    public InvalidTicketStatusTransitionException(TicketStatus current, TicketStatus requested) {
        super("Cannot change ticket status from " + current + " to " + requested);
    }
}
