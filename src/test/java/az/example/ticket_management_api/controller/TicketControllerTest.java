package az.example.ticket_management_api.controller;

import az.example.ticket_management_api.repository.InMemoryTicketRepository;
import az.example.ticket_management_api.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 * Biz evvel TicketService daxilinde olan metodlari
 * test etmishdik. Amma hemin testlerde Controller
 * ve HTTP status kodlarini yoxlamirdiq.
 *
 * @WebMvcTest vasitesile Spring MVC qatini
 * test ede bilirik.
 *
 * Bunun uchun tetbiqi ayrica run etmeye ve
 * Postman-dan sorgu gondermeye ehtiyac yoxdur.
 */
@WebMvcTest(TicketController.class)

/*
 * @WebMvcTest default olaraq bizim Service ve
 * Repository beanlerimizi avtomatik yuklemir.
 *
 * Biz ise real Service ve Repository ile
 * ishlemek istediyimiz uchun @Import vasitesile
 * hemin classlari test context-e elave edirik.
 */
@Import({TicketService.class, InMemoryTicketRepository.class})
class TicketControllerTest {

    @Test
    // void olduguna gore hech bir deyer qaytarmir.
    void createTicketReturnsCreatedAndLocation(
            /*Autowired spring e deyirki mene MockMvc
            * tipinde bir obyekt lazimdir. ApplicationContext
            * daxilinden uygun beani tap ve mene ver*/
            @Autowired MockMvc mockMvc) throws Exception {

        /*
         * Postman-da POST methodunu sechib
         * /tickets unvanina sorgu gonderirdik.
         *
         * Indi eyni emeliyyati MockMvc vasitesile
         * Java daxilinde yerine yetiririk.
         */
        mockMvc.perform(post("/tickets")

                        // Gonderdiyimiz melumatin JSON
                        // formatinda oldugunu bildiririk.
                        .contentType(MediaType.APPLICATION_JSON)

                        // Request body daxilinde ticketin
                        // melumatlarini gonderirik
                        .content("""
                        {
                            "title": "Internet Problem",
                            "priority": "HIGH"
                        }
                        """))

                // HTTP status kodunun 201 oldugunu yoxlayiriq.
                .andExpect(status().isCreated())

                // Location header-i yoxlayiriq.
                .andExpect(header().string(
                        "Location", "/tickets/1"))

                // Yaranan ticketin ID-sini yoxlayiriq.
                .andExpect(jsonPath("$.id").value(1))

                // Yeni ticketin OPEN statusunda
                // yaradildigini yoxlayiriq.
                .andExpect(jsonPath("$.status").value("OPEN"));
    }
}