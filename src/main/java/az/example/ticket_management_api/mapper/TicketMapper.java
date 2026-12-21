package az.example.ticket_management_api.mapper;

import az.example.ticket_management_api.dto.TicketResponse;
import az.example.ticket_management_api.entity.Ticket;

public final class TicketMapper {
    private TicketMapper() {}
    /*Mapperin esas ishi Ticket obyetkini goturub bundan TicketResponse yaradir.
    *
    * Neye gore private constructor ise
    *
    * Chunki bu classlardan ayrica obyekt yaratmagimiza ehtiyac yoxdur.
    *
    * Bes niye static buna ise cavab metodu bir basha class vasitesi ile chagira bilerik
    *
    * buda o demekdirki
    *
    * TicketMapper mapper = new TicketMapper() yazmaga ehtiyac qalmir.*/

    // Burda JSON yaratmiriq. Bir Java obyektinden digerine melumat kochururuk.
    public static TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt()
        );
    }
}
