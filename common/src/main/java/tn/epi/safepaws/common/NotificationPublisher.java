package tn.epi.safepaws.common;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.event.TransactionalEventListener;

/** PRODUCTEUR : publie vers RabbitMQ uniquement après le commit de la transaction. */
public class NotificationPublisher {
    private final RabbitTemplate rabbit;

    public NotificationPublisher(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @Bean
    static TopicExchange notificationExchange() { return new TopicExchange(NotificationEvent.EXCHANGE); }

    @Bean
    static MessageConverter jsonConverter() { return new JacksonJsonMessageConverter(); }

    @TransactionalEventListener
    public void publish(NotificationEvent event) {
        rabbit.convertAndSend(NotificationEvent.EXCHANGE, NotificationEvent.ROUTING_KEY, event);
    }
}
