package tn.epi.safepaws.common;

import java.util.UUID;

/** Message RabbitMQ. recipient = null : l'e-mail est envoyé au personnel du refuge. */
public record NotificationEvent(String eventId, String type, String recipient, String subject, String body) {
    public static final String EXCHANGE = "safepaws.exchange";
    public static final String ROUTING_KEY = "notification";
    public static final String QUEUE = "notification.queue";
    public static final String DLX = "safepaws.dlx";
    public static final String DLQ = "notification.dlq";

    public static NotificationEvent of(String type, String recipient, String subject, String body) {
        return new NotificationEvent(UUID.randomUUID().toString(), type, recipient, subject, body);
    }
}
