package tn.epi.safepaws.adoption;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import tn.epi.safepaws.common.*;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@Import({ResourceServerConfig.class, ConflictHandler.class, NotificationPublisher.class})
public class AdoptionServiceApplication {
    public static void main(String[] args) { SpringApplication.run(AdoptionServiceApplication.class, args); }
}
