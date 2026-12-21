package az.example.ticket_management_api.dto;


import az.example.ticket_management_api.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;

/*Sual yarana bilerki bizde artiq UpdateTicketRequest varsa biz neye gore elave
* ChangeStatusRequest yaradiriq?
*
*
* Bildiyimiz kimi biz esas UpdateTicketRequest vasitesi ile
* ticketin biletin title, description, ve priortysini butovlukde
* deyishe bilirdik. Amma statusun deyishmesi uchun ayrica biznes
* telebi kimi qeyd etmeliyik. Meselen OPEN -> IN PROGRESS -> CLOSED
* ola biler amma OPENden bir basha CLOSED ola bilmez. Ona gore de
* bizim hemin bu biznes mentiqimizi ayrica qeyd etmeliyik ki qarishmasin.
* */
public record ChangeStatusRequest
        (/*Biz burda istifachenin status gonderib gondermediyiyini
        yoxlayiriq. Amma statusun kechdinin duzgun olub olmadigini
        burda yoxlamiriq. Chunki biznes qaydasidir entityde yoxlanilir.*/

                @NotNull(message = "Status is required")
                TicketStatus status)

{
}
