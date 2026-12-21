package az.example.ticket_management_api.controller;


import az.example.ticket_management_api.dto.CreateTicketRequest;
import az.example.ticket_management_api.dto.TicketResponse;
import az.example.ticket_management_api.dto.UpdateTicketRequest;
import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;
import az.example.ticket_management_api.enums.TicketStatus;
import az.example.ticket_management_api.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/tickets")

public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }
//Spring-ə bildiririk ki, GET sorğusu gələndə bu metodu işə sal.
    @GetMapping
    //Bu metod birdən çox ticket qaytara bildiyi üçün List istifadə edirik.
    //
    //
    //Niyə List<Ticket> yazmırıq?
    //Müəllimin Mərhələ 4-də qoyduğu tələbə görə entity birbaşa client-ə qaytarılmamalıdır.
    // Buna görə əvvəl yaratdığımız TicketResponse DTO-dan istifadə edirik.
    public List<TicketResponse> getTickets(

            //required = false
            //Parametrin məcburi olmadığını bildirir.
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority) {

        return ticketService.getTickets(status, priority);
    }


    // For ex: GET /tickets/5
    @GetMapping("/{id}")
    //PathVariable URL deki ID deyerini gorur ve bunu long tipine chevirir.
    // ID unique oldugu uchun bizim List<TicketResponse> yazmagimiza ehtiyac yoxdur.
    public TicketResponse getTicketById(@PathVariable Long id){

        // ID ni service qatina gonderirik
        // Eger ticket varsa DTO chevrilerek qaytarilir.
        //Tapilmasa TicketNotFoundException gonderir
        return ticketService.getTicketById(id);
    }


    /*Biz evvel GET metodundan istifade ederek movcud ticketleri
    * elde edirdik. Amma indi bize yeni ticket elave etmek lazimdir.
    * Buna gorede biz POST istifade edirik.
    *
    * Sual yarana biler ki, biz neye gore @RequestBody istifade edirik
    * Istifadechi Postman vasitesi ile melumatlari JSON formatina
    * request body e gonderir. Spring jackson vasitesi ile hemin json-u
    * bizim CreateTicketRequest e obyektine chevirir. Bu prosesin
    * nezerriyede adi Deserialization adlanir.
    * */

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @RequestBody CreateTicketRequest request
            )
    /*Biz CreateTicketRequest daxilinde olan meulumatlari
    * goturub TicketService daxilinde createTicket metoduna otururuk
    *
    * record istidade etdiyimiz uchun getTitle() yerine title() yaziriq.*/
    { TicketResponse response = ticketService.createTicket(
            request.title(),
            request.description(),
            request.priority()
    );

        /*Sual yarana bilerki biz neye gore URI yaradririq.
        * Yeni ticket yaradildiqdan sonra user e hemin ticketi hansi unvandan
        * elde ede bilceyini bildirmek uchun Location header istifade edirik.
        * Meselen yaranan ticketin IDsi 5 olarsa location /tikets/5 olacaq*/
        URI location = URI.create("/tickets/" + response.id());

        /*Biz adi TicketResponse qaytarsaydiq Spring default olaraq
        * ugurlu cavab uchun 200 OK qaytaracaqdi. Amma biz yeni ticket
        * yaratdigimiz uchun 201 qaytarmliyiq
        *
        * created(location) hem 201 kodunu teyin edir, hemde
        * Location header elave edir. body(response) ise yaranan ticketin
        * melumatlarini response body daxilinde qaytarir.*/


        return ResponseEntity.created(location).body(response);

    }


   /*Biz POST vasitesi ile yeni ticket yaradiriq. Amma indi movcud
   * olan ticketin melumatlarini deyishdmek istedyimiz uchun PUT istifade edirik
   *
   * Sual biz hem @PathVariable hemde @RequestBody istifade edirik?
   *
   * @PathVariable vasitesi ile hansi tikceti deyishceyimizi mueyyen edirik
   *
   * @RequestBody vasitesi ile hemin ticketin yeni melumatlarini qebul ediirk.*/

    @PutMapping("/{id}")

    public TicketResponse updateTicket(
            @PathVariable long id,
            @RequestBody UpdateTicketRequest request
            )
    {
        /*URL den gelen IDni ve request body daxilinde
        * gelen melumatlari service qatina otururuk
        * Biz burda yeni ticket yaratmiriq, movcud olan ticketin melumatlarini yenileyirik
        * Bu bize 200 OK qaytarmlaidi.*/

        return ticketService.updateTicket(
                id, request.title(), request.description(), request.priority()
        );

    }



}



