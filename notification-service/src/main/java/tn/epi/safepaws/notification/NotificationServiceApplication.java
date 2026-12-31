package tn.epi.safepaws.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import tn.epi.safepaws.common.*;

@SpringBootApplication
@Import({ResourceServerConfig.class, ConflictHandler.class})
public class NotificationServiceApplication {
    public static void main(String[] args) { SpringApplication.run(NotificationServiceApplication.class, args); }
}
