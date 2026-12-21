package az.example.ticket_management_api.dto;

import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;

/*Sual: bizim artiq CreateTicketRequest recordumuz var ve her ikisindede
* eyni fieldler var. Bes neye gore yeniden UpdateTicketRequest yaradiriq?
* Hal hazirda her ikisinde eyni fieldler olsadsa gelecekde
* biznes qaydalari deyishe biler
*
* Meselen ticket yaradanda description mecburi olmaya biler
* amma update edende mecburi ola biler.
*
* Her ehtimala qarshi biz bunlari ayri saxlayaq birinde
* etdiyimiz deyishilik digerine tesir etmesinin qarshisini aliriq
* */

public record UpdateTicketRequest (
        String title,
        String description,
        TicketPriority priority){
}
