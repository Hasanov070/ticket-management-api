package az.example.ticket_management_api.dto;


import az.example.ticket_management_api.enums.TicketPriority;
import az.example.ticket_management_api.enums.TicketStatus;

import java.time.LocalDateTime;

/*Data Transfer Object
* Melumatlarin layerler ve sistemler arasinda oturulmesi uchun istfiade olunur.*/


/*Sual yarana bilerki, biz neye gore ayrica TicketResponse yaratmishiq buna esas sebeb bundan ibaretdirki
bizim elemizde ticket class i var bunun daxilinde de business metoodlari var. Servicesin xaricine hemin mutable
obyekti otursek bashqa kodu deyishdire biler, biz ise sadece hemin andaki melumati qaytarmaq isteyirik,
*/


public record TicketResponse ( Long id,
                               String title,
                               String description,
                               TicketPriority priority,
                               TicketStatus status,
                               LocalDateTime createdAt)
{

}

