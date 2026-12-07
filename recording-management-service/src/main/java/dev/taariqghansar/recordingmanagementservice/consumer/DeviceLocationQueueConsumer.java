package dev.taariqghansar.recordingmanagementservice.consumer;

import dev.taariqghansar.recordingmanagementservice.consumer.message.DeviceLocationMessage;
import dev.taariqghansar.recordingmanagementservice.service.DeviceLocationService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class DeviceLocationQueueConsumer {

    enum Outcome { ACK, REJECT, REQUEUE }

    private final ObjectMapper objectMapper;
    private final DeviceLocationService deviceLocationService;

    @RabbitListener(
            queues = "${rabbitmq.device-locations.queue}",
            containerFactory = "manualAckListenerContainerFactory"
    )
    public void consume(Message message,
                        Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        switch (process(message)) {
            case ACK -> channel.basicAck(deliveryTag, false);
            case REJECT -> channel.basicReject(deliveryTag, false);
            case REQUEUE -> channel.basicNack(deliveryTag, false, true);
        }
    }

    Outcome process(Message message) {
        DeviceLocationMessage location;
        try {
            location = objectMapper.readValue(message.getBody(), DeviceLocationMessage.class);
        } catch (JacksonException exception) {
            log.error("Could not deserialize device location message", exception);
            return Outcome.REJECT;
        }

        if (location == null
                || location.deviceId() == null || location.deviceId().isBlank()
                || location.timestamp() == null
                || !Double.isFinite(location.lat()) || location.lat() < -90 || location.lat() > 90
                || !Double.isFinite(location.lon()) || location.lon() < -180 || location.lon() > 180) {
            log.warn("Device location must include deviceId and timestamp with valid coordinates");
            return Outcome.REJECT;
        }

        try {
            var savedLocation = deviceLocationService.save(location);
            log.debug("Saved location ping {} for device {} at ({}, {}) at {}",
                    savedLocation.id(), savedLocation.deviceId(), savedLocation.lat(),
                    savedLocation.lon(), savedLocation.timestamp());
            return Outcome.ACK;
        } catch (Exception exception) {
            log.error("Transient failure saving location ping; requeuing message", exception);
            return Outcome.REQUEUE;
        }
    }
}
