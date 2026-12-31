package tn.epi.safepaws.notification;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String eventId;
    private String type;
    private String recipient;
    private String subject;
    private String body;
    private Instant createdAt;
    private boolean emailSent;
}
