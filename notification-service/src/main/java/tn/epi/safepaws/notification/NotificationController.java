package tn.epi.safepaws.notification;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) { this.repository = repository; }

    @GetMapping("/api/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Notification> all() { return repository.findAll(); }
}
