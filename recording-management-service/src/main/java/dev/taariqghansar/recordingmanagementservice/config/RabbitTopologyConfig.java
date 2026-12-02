package dev.taariqghansar.recordingmanagementservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares dead-letter resources. The recording-events queue is broker-managed
 * and is intentionally not declared here because its existing arguments differ.
 */
@Configuration
@EnableConfigurationProperties(RabbitTopologyProperties.class)
public class RabbitTopologyConfig {

    @Bean
    DirectExchange deadLetterExchange(RabbitTopologyProperties p) {
        return new DirectExchange(p.deadLetterExchange(), true, false);
    }

    @Bean
    Queue deadLetterQueue(RabbitTopologyProperties p) {
        return QueueBuilder.durable(p.deadLetterQueue()).quorum().build();
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange, RabbitTopologyProperties p) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(p.deadLetterRoutingKey());
    }
}
