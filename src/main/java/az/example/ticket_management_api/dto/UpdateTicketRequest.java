package az.example.ticket_management_api.dto;

import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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

        /*Biz yeni ticket yaradanda validation istifade etdiyimiz kimi
        * movcud tikceti update edende de validation istifade etmeliyik.
        *
        * Eks halda user duzgun melumatlar tikcer yaradib sonradan ticketin
        * valuesin deyishe meselen null ede biler.*/
        @NotBlank(message = "Title is required")
        @Size(
                max = Ticket.MAX_TITLE_LENGTH,
                message = "Title cannot exceed {max} characters")
        String title,

        /*CreateTicket oldugu kimi bizde description bosh ola bileceyinden
        * oldugu kimi saxlaxyiq.*/
        String description,


        /*Priority enum oldugundan biz @NotNull istifade edeceyik*/
        @NotNull(message = "Priority is required")
        TicketPriority priority){
}
