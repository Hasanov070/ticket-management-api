package az.example.ticket_management_api.dto;

import az.example.ticket_management_api.enums.TicketPriority;

public record CreateTicketRequest(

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
        String description,
        TicketPriority priority
) {    }




