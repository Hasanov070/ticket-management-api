package az.example.ticket_management_api.dto;

import az.example.ticket_management_api.entity.Ticket;
import az.example.ticket_management_api.enums.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
/*| Dəyər | @NotNull | @NotEmpty | @NotBlank |
|   ---|---|---|---|
|    `null` | ❌ | ❌ | ❌ |
|       `""` | ✅ | ❌ | ❌ |
| `"    "` | ✅ | ✅ | ❌ |
| `"Internet Problem"` | ✅ | ✅ | ✅ |*/

        /*Sual yarana bilerki, biz neye gore title uchun
        * @NotNull istifade etmedik?
        *
        * Eger biz @NotNull istifade etsek user
        * bosh string ve ya sadece boshluqlardan ibaret
        * title gondere biler.
        *
        *
        * @NotBlank istifade etdikde ise hem null,
        * hem bosh string, hemde yanliz boshluqlardan
        * ibaret olan deyerler qebul edilmir.
        *
        * @NotEmpty olsa user istese bosh string gondermish ola biler.
        *
        * @Size vasitesi ile title uzunlugu maksimum 120 simvol olaraq mueyyen edilib.*/
        @NotBlank(message = "Title is required")
        @Size(
                max = Ticket.MAX_TITLE_LENGTH,
                message = "Title cannot exceed {max} characters")

        /*
         * Sual yarana biler ki bizde artiq Ticket classi varsa
         * neye gore elave olaraq CreateTicketRequest yaradiriq?
         *
         * Bildiyimiz kimi bizim Ticket classimizda 6 field var.
         * Amma istifadechi yeni ticket yaradanda bize sadece
         * title, description ve priority gondermelidir.
         *
         * ID-ni repository yaradir, status ve createdAt ise
         * Ticket constructoru daxilinde teyin olunur.
         *
         * Bizde istifadechiden gelen melumatlari qebul etmek
         * uchun ayrica DTO yaradiriq. Belelikle istifadechinin
         * hansi melumatlari gondere bileceyini mueyyen edirik.
         */


        String title,

        /*Description biznes qaydalarina esasen mecburi deyil
        * ona gore elave validation istifade etmirik*/
        String description,


        /*Bildiryimiz kimi priority String deil, enum tipindedir.
        * @NotBlank string tipleri uchun istifade olunur, ona gore de biz
        * burda @NotNull istfade edirik*/
        @NotNull(message = "Priority is required")
        TicketPriority priority



) { }




