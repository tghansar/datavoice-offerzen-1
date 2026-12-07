package dev.taariqghansar.recordingmanagementservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares dead-letter resources. The recording-events and device-location
 * queues are broker-managed and are intentionally not declared here.
 */
@Configuration
@EnableConfigurationProperties({RmqRecordingEventConfig.class, RmqDeviceLocationConfig.class})
public class RabbitTopologyConfig {

    @Bean
    DirectExchange deadLetterExchange(RmqRecordingEventConfig p) {
        return new DirectExchange(p.deadLetterExchange(), true, false);
    }

    @Bean
    Queue deadLetterQueue(RmqRecordingEventConfig p) {
        return QueueBuilder.durable(p.deadLetterQueue()).quorum().build();
    }

    @Bean
    Binding deadLetterBinding(@Qualifier("deadLetterQueue") Queue deadLetterQueue,
                              @Qualifier("deadLetterExchange") DirectExchange deadLetterExchange,
                              RmqRecordingEventConfig p) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(p.deadLetterRoutingKey());
    }

    @Bean
    DirectExchange deviceLocationDeadLetterExchange(RmqDeviceLocationConfig p) {
        return new DirectExchange(p.deadLetterExchange(), true, false);
    }

    @Bean
    Queue deviceLocationDeadLetterQueue(RmqDeviceLocationConfig p) {
        return QueueBuilder.durable(p.deadLetterQueue()).quorum().build();
    }

    @Bean
    Binding deviceLocationDeadLetterBinding(
            @Qualifier("deviceLocationDeadLetterQueue") Queue queue,
            @Qualifier("deviceLocationDeadLetterExchange") DirectExchange exchange,
            RmqDeviceLocationConfig p) {
        return BindingBuilder.bind(queue).to(exchange).with(p.deadLetterRoutingKey());
    }
}
