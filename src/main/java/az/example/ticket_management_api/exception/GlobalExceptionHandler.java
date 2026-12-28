package az.example.ticket_management_api.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;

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

    /*Sual yarana bilerki biz neye gore burda 400 ve 422 yerine 409 conflixr istifade edirik?
    * Bildiyimiz kimi bizim ticketlerin status kechidleri mueyyen biznes qaydalarina esaslanir
    *
    * Meselen OPEN olan ticketi bir basha CLOSED veziyyetine kechire bilmerik
    *
    * Userin gonderdiyi JSON duzgundur ve closed bizim enum da var. Amma ticketin veziyyetine
    * bu emeliyyata icaze vermir.
    *
    * Eger hemin ticket in IN_PROGRESS veziyyetinde olsaydi eyni sorgu ugurla icra alinacaqdi.
    *
    * Buna gore problemin ticketin hazirki veziyyeti ile elaqali oldugunu nezere alaraq
    * 409 Conflict istifade edirik*/


    @ExceptionHandler(InvalidTicketStatusTransitionException.class)
    public ProblemDetail handleInvalidTicketStatusTransition(
            InvalidTicketStatusTransitionException exception
    )
    {
        /*HttpStatus.Conflict vasitesi ile 409 status kodunu teyin edirik.
        *
        * exception.getMessage() ise istifadechiye hansi statusdan hansi status kechidin
        * mumkun olmadigin deyirik*/

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage()
        );
    }

    /*Bele bir sual yanara bilerki, bes biz neye gore bir basha IllegalStateException atmadiq
    *
    * @ExceptionHandler(IllegalStateException.class)
    *
    * Bele yazdigmiz halda gelecekde programda bele br problem yashansa o zaman IllegalStateException
    * yarana biler ve sehven 409 qaytara bilerik
    *
    *
    * Ona gore konkret exception yaziriq.*/


 /*Men burda problemDetail ile tanish oldum burda gorurem kii biz isteyimiz shekilde framework
 * vasitesi ile problemDetail daxilinde olan fieldleri qeyd ede bilerik bu hamisi ucuhn vacib deil
 * yazmagimiza sadece olaraq belede yazmaq olardi
 *
 *
 * /*
  * Yeni ProblemDetail obyekti yaradiriq ve
  * HTTP status kodunu 404 olaraq teyin edirik.
  */
// ProblemDetail problem = ProblemDetail.forStatus(
//         HttpStatus.NOT_FOUND
// );

//    // Xetanin novunu mueyyen eden URI teyin edirik.
//    problem.setType(URI.create("/errors/ticket-not-found"));
//
//    // Xetanin umumi bashligini yaziriq.
//    problem.setTitle("Ticket Not Found");
//
//    // Exception daxilinde olan etrafli mesaji gotururuk.
//    problem.setDetail(exception.getMessage());
//
//    /*
//     * Istifadechinin hansi URL-e sorgu gonderdiyini
//     * avtomatik olaraq elde edirik.
//     */
//    problem.setInstance(URI.create(request.getRequestURI()));
//
//    // Elave olaraq ozumuzun mueyyen etdiyi field yarada bilirik.
//    problem.setProperty("errorCode", "TICKET_NOT_FOUND");
//
//    // Hazir ProblemDetail obyektini qaytaririq.
//    return problem;


/*Bize bellidir ki DTO daxilinde @NotBlank @NotNull ve @Size annotationlarindan istifade etmishik
*
* Eger user bu qaydalaya uygun olmayan melumat gondererse Spring validation zamani
* MethodArgumentNotValidException yaradir.
*
* Biz ise bu exceptionu tutaraq istifadechiye hansi fieldde ne sehv oldugunu gostermek
* isteyirik
* */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(
            MethodArgumentNotValidException exception
    )
    {
        // 400 status kodu ile ProblemDetail yaradiriq.
        ProblemDetail problem = ProblemDetail.forStatus(
                HttpStatus.BAD_REQUEST
        );

        problem.setTitle("Validation Failed");

        problem.setDetail("One or more fields are invalid");


        /*Eyni zamanda bir neche field sehv ola biler. Meselen hem title bosh
        * ola biler hemde priorrity null ola biler
        *
        *Ona gore butun xetalari saxlamaq uchun Map yaradiriq
        *
        * Bizde her fieldin adini key olaraq, xeta mesajini ise value olaraq
        * saxlayiriq.*/


        Map<String, String> errors = new LinkedHashMap<>();

        /*getBindingResult() validation neticlerini elde etmek uchun istifade olunmur
        *
        * getFieldErrors() ise yanliz fieldlerle elaqeli olan xetalarin siyahisini qyatarir*/

        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();

        /*Kohne projectde Ticket obyektlerini for dovru vasitesi ile tapirdiq.
        *
        * Indi ise eyni qaydada FieldError obyektlerini gezib tapacayiq*/

        for (FieldError error : fieldErrors){

            //Sehv olan fieldin adini gotuturuk
            String field = error.getField();


            //DTO daxilinde yazdigimiz xeta mesajini gotururuk
            String message = error.getDefaultMessage();

            //Eger mesaj yoxdursa ozumuz mesaj teyin edirik

            if (message == null){
                message = "Invalid value";
            }
            /*Fieldin adini ve xeta mesajini Mape elave edirik
            *
            * putIfAbsent istifade edirik ki eyni field uchun bir neche xeta yaranarsa
            * ilk yazilan mesaj deyishmesin*/

            errors.putIfAbsent(field, message);

        }

        /*ProblemDetail daxilinde errors adli elave field
        * yaradiriq ve hazirladigimiz Map-i ora elave edirik*/

        problem.setProperty("errors",errors);

        return problem;


    }

    /*Sual yarana bilerki biz artig validation uchun exception handler yazmishiqsa neye
    * gore elave olaraq exception bu exception handleri yaziriq?
    *
    *
    *
    * Bildiyimiz kimi TicketPriority enum daxilinde LOW, MEDIUM, HIGH olaraq deyerleri var
    *
    * Eger user URGENT gondererse Jackson bu deyeri TicketPriority enuma una chevire
    * bilmeyecek
    *
    * Bu zaman hele validation merhelesine chatmadan HttpMessageNotReadableException yarancaq*/


    @ExceptionHandler(HttpMessageNotReadableException.class)
            public ProblemDetail handleInvalidRequestBody()
    {
        //400 Bad request statusu ile obyekt yaradiriq.
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        //Xetanin bashligini teyin edirik
        problem.setTitle("Invalid Request Body");

        /*User Spring ve Jacksnonun texniki mesajlarini gostermemek uchun
        * ozumuz umumi xeta mesaji yaziriq.*/

        problem.setDetail(
                "Invalid JSON format or unsupported field value"
        );

        return problem;
    }

    /*Sual yarana bilerki biz neye bu defe metodun parametrin yazmadiq
    *
    * Sebeb bundan ibaretdirki
    *
    * evvel biz yazanda public ProblemDetail handleTicketNotFound(TicketNotFoundException exception)
    * chunki metod daxilinde exception obyektinden istifade edirikdik
    *
    * exception.getMessage()
    *
    * Amma burda ise xeta mesajini ozumuz yaziriq.*/

    /*Sual yanara bilerki bir artiq sehv enum deyerleri
    * uchun exceptionhandler yazmishiqsa neye gore yenidne buna ehtiyacyimiz var
    *
    * evvelki exception handles JSON body daxiliinde gelen melumatlarla elaqeli idi
    *
    * Ama indi melumat bize URL vasitesi ile gelir
    *
    * Meselen bizim getTicketById metodumuz Long tipinde ID qebul edir.
    * Eger istifadechi /tickets/abc gondererse Spring abc deyerini long
    * tipine chevire bilmeyecek
    *
    * Eyni problem /tickets&priority=URGENT sorgusunda da bash vere biler*/


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception){

        /*Sual yarana bilerki getName() ne edir?
        * Bu metod bize userin sehv deyer gonderdiyi paramentrin adini qaytarir
        * meselen id, priority, ve ya status*/

        String field = exception.getName();

        //400 Bad request statusu ile obyekt yaradiriq
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        //Xetanin bashligini teyin edirik
        problem.setTitle("Invalid Request Parameter");

        //Istifadechiye hansi parametrde sehv etdiyini bildiririk
        problem.setDetail("Invalid value for parameter '" + field + "'");

        return problem;

    }

    /*Gözlənilməz xəta → 500, stack trace client-ə getməsin.
    *
    * Indiyene qeder basha vere bilecek butun exception snerilerini biz onceden texmin
    * edib yazmishdiq
    *
    * amma biz develoepr olaraq butun xetalari onceden dushune bilmerik
    *
    * Meselen
    *
    * String title = null;
    * System.out.println(title.length());
    *
    * Burda NullPointerException yarancaq
    *
    *
    * StackTrace nedir?
    *
    * java.lang.NullPointerException
    at TicketService.createTicket(TicketService.java:35)
    at TicketController.createTicket(TicketController.java:48)
    *
    *
    * buna biz stack trace deyirik
    *
    *
    * Bu bize gosterirki hansi exceptionlar yaranib
    * hansi class da yaranib
    * hansi metodda yaranib
    *
    * Bu melumatlar bizim uchundu user e gonderilmemelidir.
    *
    * Logging nedir bes?
    *
    * Logging adindan da belli oldugu kimi programda bash veren hadiseleri qeyd etmek
    * uchundur,
    *
    * onceden biz yazanda System.out.println("Something went wrong")
    *
    *
    * Spring de biz ustunluyumuz olaraq Loggerden istifade ede bilerik
    *
    * log.error("Unexpected server error", exception);
    *
    *
    * | Logging səviyyəsi | Məqsədi |
    | TRACE | Çox detallı izləmə |
    | DEBUG | Proqramın analiz edilməsi |
    | INFO | Normal hadisələr |
    | WARN | Xəbərdarlıq |
    | ERROR | Xətalar |*/


    /*Biz program daxilinde bash veren gozlenilmez xetalari qeyd etmek uchun
    * Logger istifade edirik
    *
    * LoggerFactory vasitesile GlobalExceptionHandler classi uchun Logger elde edirik
    * static oldugu uchun ise sonradan bashqa Logger obyektine yonlendire bilmerik*/

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /*Sual yarana bilerki biz artiq bir neche exception handler yazmishiqsa neye gore elave oalraq
    * Exception.class istifade edirik?
    *
    * Biz program daxilinde bash vere bilecek butun xetalari evvel bilmirik
    *
    * Ona gore daha konkret handler terefinden qarshilanmayan exceptionlari
    * burda idare edirik*/

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception exception
    )
    {
        /*Spring in ozunun HTTP statusu olan xetalarini sehvlikle 500 statusunu
        * chevirmemek uchun ErrorResponse olub olmadigini yoxlayiriq
        *
        * Meselen POST /ticket/abc sorgusu zamani yaranan 405 statusunu qoruyuruq*/

        if(exception instanceof ErrorResponse error){
            return new ResponseEntity<>(
                    error.getBody(),
                    error.getHeaders(),
                    error.getStatusCode()
            );
        }
        /*Xetanin etrafli melumatlarini ve stack trace i server terefinde qeyd edirik ki,
        * developer problemin sebebini arashdira bilsin*/

        log.error("Unexpected server error", exception);

        //500 status kodu ile ProblemDetail yaradiriq
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred"
        );

        /*Client e daxili exception mesajini ve stack trace melumatlarini gondermirik*
         */

        return ResponseEntity.internalServerError().body(problem);
    }

    /*Niye instanceof ErrorResponse yazdiq?
    *
    * Biz evvelceden bele yazmishdiq
    *
    * POST /tickets/abc
    *
    *
    * Eger sadece exceptionlari tutub 500 qaytarsaydiq hemin 405 xetasinida sehven 500 e
    * chevire bilerdik
    *
    * Ona gore yoxlayiriq
    * if (exception instanceof ErrorResponse error)
    * Bu yuxardaki yazdigimiz exception un Springin ErrorResponse istifade edib etmeidyini yoxlayir
    *
    *
    * NOTE: BU HISSEYE YENE QAYIDACAM!*/







}
