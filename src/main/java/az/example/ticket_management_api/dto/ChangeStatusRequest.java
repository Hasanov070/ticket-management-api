package az.example.ticket_management_api.dto;


import az.example.ticket_management_api.enums.TicketStatus;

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
        (TicketStatus status)

{
}
