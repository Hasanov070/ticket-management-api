package az.example.ticket_management_api.controller;


import az.example.ticket_management_api.dto.ChangeStatusRequest;
import az.example.ticket_management_api.dto.CreateTicketRequest;
import az.example.ticket_management_api.dto.TicketResponse;
import az.example.ticket_management_api.dto.UpdateTicketRequest;
import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;
import az.example.ticket_management_api.enums.TicketStatus;
import az.example.ticket_management_api.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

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
            /*@RequestBody vasitesi ile JSON melumatlarini java
            * obyektine cheviririk
            *
            * @Valid vasitesile yarana obyetkin daxilinde yazdigimiz
            * validation qaydalarini yoxlayiriq.
            *
            * Eger validation ugursuz olarsa Controller
            * metodunun daxilinde kod icra olunmur.*/
            @Valid @RequestBody CreateTicketRequest request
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
            @Valid @RequestBody UpdateTicketRequest request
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

    /*Biz bundan once PUT vasitesi ile biletin valuelarini
    * update ede bilirdik ama indi bize yanliz biletin
    * statsunu deyishmek qalirsa biz bunu PATCH istifade ederek
    * ede bilerik. PATCH in esas main ideyasi mueyyen hisseni deyishmek uchundur.
    *
    * Meselen: /tickets/5/status geldikde IDsi 5 olan
    * biletin sadece statusunu deyishirik.
    *
    * */

    @PatchMapping("/{id}/status")
    public TicketResponse changeTicketStatus
            (
                    @PathVariable long id,
                    @Valid @RequestBody ChangeStatusRequest request
                    )
    {
        /*
        * @PathVariable vasitesi ile hansi ticketin
        * statusunu deyisheceyimizi mueyyen ediirk
        *
        * @RequestBody vasitesi ile istifadechinin
        * gonderdiyi yeni statusu qebul edirik
        *
        *
        * Bes yaxshi eger bizim business qaydamiz varsa
        * onu burda neye gore yazmiriq sebeb bundan
        * ibaretdirki onsuzda bu hemin qayda Ticketin
        * ichinde yazilib. Controllerin esas vezifesi
        * HTTP sorgusunu qebul edib Service qatina oturmekdir.*/


        return ticketService.changeTicketStatus(id,
                request.status());
    }

        /*Biz evvel ticket yaratmaq, melumatlarini yenilemek, ve statusunu
        * deyishdirmek uchun metodlar yazmishdiq.
        * Indi ise movcud ticketleri silmek uchun DELETE metodundan istifade edececik.
        * Sual yarana bilerki neye gore biz @RequestBody istifade etmedik.
        * Buna sebeb biz bileti IDsine gore sileceyik bunun uchunde bize
        * biletin bodysi lazim deil.*/

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable long id){
        /*Contoller biletin var olub olmadigini yoxlamir, bu ishi service gorecek,
        * eger ticketin yoxdursa Service ozu TicketNotFoundException atacaq.*/

        ticketService.deleteTicket(id);

        /*Ticket ugurla silindikden sonra istifadechiye geri qaytarcigimiz
        * melumat olmadigindan bizimde successfull oldugu bilmek uchun
        * 204 No Content qaytaririq.
        * noContent() status kodunu 204 olaraq teyin eliyir, build ise body olmadan
        * HTTP cavabini tamamlayir.*/

        return ResponseEntity.noContent().build();
    }

    /*Bu hissede neye gore ResponseEntity<Void> yazdiq onu oyrenceyik
    *
    * | Return type | Mənası |
| `TicketResponse` | Bir ticket qaytarır |
| `List<TicketResponse>` | Ticket siyahısı qaytarır |
| `ResponseEntity<TicketResponse>` | HTTP status, header və ticket qaytara bilir |
| `ResponseEntity<Void>` | HTTP cavabı qaytarır, body üçün məlumat nəzərdə tutulmur |*/

    /*Bes yaxshi Void ile void arasindaki ferq nedir?
    * void hech bir deyer qaytarmadigini bildirir
    *
    * Void ise java Classidir.*/

}



