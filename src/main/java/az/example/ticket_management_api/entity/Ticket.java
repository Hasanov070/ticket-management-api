package az.example.ticket_management_api.entity;

import az.example.ticket_management_api.enums.TicketPriority;
import az.example.ticket_management_api.enums.TicketStatus;
import az.example.ticket_management_api.exception.InvalidTicketStatusTransitionException;

import java.time.LocalDateTime;
//Neye gore public final class yazmishiq?
//public - difer packagelardan istifade ede biler
// final - bashqa bu classdan inheritance ala bilmez
public final class Ticket {
// fieldler private dirki kenardan deyishdirilmeyin istemirik
    private final Long id;
    private final LocalDateTime createdAt;

    private String title;
    private String description;

    private TicketPriority priority;
    private TicketStatus status;

    public static final int MAX_TITLE_LENGTH = 120;

    public Ticket(
            Long id,
            String title,
            String description,
            TicketPriority priority) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Ticket ID must be positive"
            );
        }
        this.id = id;

        updateTicket(title, description, priority);

        this.status = TicketStatus.OPEN;

        this.createdAt = LocalDateTime.now();
    }
/*Bu hissede ancaq 3 field deyishe biler bunlar
* title
* description
* priority
*
*
* amma ashigidakilar deyishdirile bilmez
* id
* createdAt
* status
* */
    /*Bir sual yarana bilerki neye gore biz constructor daxilinde updateTicket
    * chunki yeni ticket yaradanda da da yenileyende de eyni qaydalar tetbiq olunur
    * Bununla birlikde eyni validation kodunu iki defe yazmiriq.*/
    public void updateTicket(
            String title,
            String description,
            TicketPriority priority
    ) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Title cannot be blank"
            );
        }

        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(
                    "Title cannot exceed " + MAX_TITLE_LENGTH + " characters"
            );
        }
        if (priority == null) {
            throw new IllegalArgumentException(
                    "Priority is required"
            );
        }

        this.title = title.trim();

        this.description = description == null ? "" : description;

        this.priority = priority;
    }

    public void changeTicketStatus(TicketStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (this.status == TicketStatus.OPEN && newStatus != TicketStatus.IN_PROGRESS) {
            throw new InvalidTicketStatusTransitionException(status, newStatus);
        }

        if (this.status == TicketStatus.IN_PROGRESS && newStatus != TicketStatus.CLOSED) {
            throw new InvalidTicketStatusTransitionException(status, newStatus);
        }

        if (this.status == TicketStatus.CLOSED && newStatus != TicketStatus.OPEN) {
            throw new InvalidTicketStatusTransitionException(status, newStatus);
        }

        this.status = newStatus;
    }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }




}
