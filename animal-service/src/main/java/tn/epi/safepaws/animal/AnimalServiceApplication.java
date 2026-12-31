package tn.epi.safepaws.animal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import tn.epi.safepaws.common.*;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Import({ResourceServerConfig.class, ConflictHandler.class, NotificationPublisher.class})
public class AnimalServiceApplication {
    public static void main(String[] args) { SpringApplication.run(AnimalServiceApplication.class, args); }
}
