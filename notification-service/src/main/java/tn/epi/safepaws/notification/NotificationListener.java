package tn.epi.safepaws.notification;

import java.time.Instant;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tn.epi.safepaws.common.NotificationEvent;

/** CONSOMMATEUR : enregistre la notification puis envoie l'e-mail. */
@Component
public class NotificationListener {
    private final NotificationRepository repository;
    private final JavaMailSender mailSender;
    private final String staffEmail;

    public NotificationListener(NotificationRepository repository, JavaMailSender mailSender,
            @Value("${app.staff-email}") String staffEmail) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.staffEmail = staffEmail;
    }

    @RabbitListener(queues = NotificationEvent.QUEUE)
    public void onEvent(NotificationEvent event) {
        var n = repository.findByEventId(event.eventId()).orElseGet(() -> create(event));
        if (n.isEmailSent()) return; // idempotence

        var mail = new SimpleMailMessage();
        mail.setFrom("noreply@safepaws.tn");
        mail.setTo(n.getRecipient());
        mail.setSubject(n.getSubject());
        mail.setText(n.getBody());
        mailSender.send(mail); // en cas d'échec : nouvelles tentatives puis DLQ
        n.setEmailSent(true);
        repository.save(n);
    }

    private Notification create(NotificationEvent e) {
        var n = new Notification();
        n.setEventId(e.eventId());
        n.setType(e.type());
        n.setRecipient(e.recipient() == null ? staffEmail : e.recipient());
        n.setSubject(e.subject());
        n.setBody(e.body());
        n.setCreatedAt(Instant.now());
        return repository.save(n);
    }
}
