package tn.epi.safepaws.notification;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.epi.safepaws.common.NotificationEvent;

/** File principale + Dead Letter Queue. */
@Configuration
public class RabbitConfig {

    @Bean
    Declarables topology() {
        var exchange = new TopicExchange(NotificationEvent.EXCHANGE);
        var queue = QueueBuilder.durable(NotificationEvent.QUEUE)
                .deadLetterExchange(NotificationEvent.DLX)
                .deadLetterRoutingKey(NotificationEvent.DLQ)
                .build();
        var dlx = new DirectExchange(NotificationEvent.DLX);
        var dlq = QueueBuilder.durable(NotificationEvent.DLQ).build();
        return new Declarables(exchange, queue, dlx, dlq,
                BindingBuilder.bind(queue).to(exchange).with(NotificationEvent.ROUTING_KEY),
                BindingBuilder.bind(dlq).to(dlx).with(NotificationEvent.DLQ));
    }

    @Bean
    MessageConverter jsonConverter() { return new JacksonJsonMessageConverter(); }
}
