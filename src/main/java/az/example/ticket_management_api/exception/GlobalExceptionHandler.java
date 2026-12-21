package az.example.ticket_management_api.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*Sual yarana bilerki, biz neye gore ayrica GlobalExceptionHandler classi yaradiriq.
*
* Kohne console proyektimizde exceptionlari
* try-catch vasitesi ile idare edirdik.
* Amma indi bziim bir neche endpointimiz var
* ve eyni exception muxtelif endpointlerde
* bash vere biler.
*
*
* Her metod daxliinde eyni try-catch yazmamaq uchun exceptionlari
* bir yerde idare edirdik
*
* @RestControllerAdvice vasitesi Spring e bildirir ki,
* bu class Controller de yaranan ve ya ora oturulen
* exceptionalri idare edecek*/

//Spring e bildirirki, bu class controller uchun umimi exception handling
// qaydalarini saxlayir
@RestControllerAdvice
public class GlobalExceptionHandler{

    /*@ExceptionHandler vasitesile Spring e bildirirk ki,
    * TicketNotFoundException bash verdikde bu metodu ishe salsin.
    *
    * Meselen user sistemde movcud olmayan ID ile ticket axtardiqda
    * Service daxilinde TicketNotFoundException atilacaq.
    *
    * Spring hemin exception obyektini bu metoda paramatr olaraq goturecek*/
// Bu annotation hansi exception bash verdikde metodun chagrilacagini mueyyen edir.
    // Buradaki .lass exception tipini gosterir. Yeni exception obyekti yatarmir.
    @ExceptionHandler(TicketNotFoundException.class)
    //Ashagidaki exception Service daxilinde yaradilib atilmish exception obyektine referendir.
    public ProblemDetail handleTicketNotFound(TicketNotFoundException exception){

        /*ProblemDetail vasitesile standart formada xeta cavabi hazirlayiriq.
        *
        *
        * HttpStatus.NOT_FOUND 404 statusunu bildirir.
        * ex.getMessage() ise exception yaradilan zaman super() daxilinde
        * yazdigimiz mesaji elde edir.*/

        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                exception.getMessage());

    }

}
