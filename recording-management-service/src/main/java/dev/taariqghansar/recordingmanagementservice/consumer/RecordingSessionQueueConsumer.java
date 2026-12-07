package dev.taariqghansar.recordingmanagementservice.consumer;

import dev.taariqghansar.recordingmanagementservice.consumer.message.RecordingEventMessage;
import dev.taariqghansar.recordingmanagementservice.service.RecordingSessionService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class RecordingSessionQueueConsumer {

    enum Outcome { ACK, REJECT, REQUEUE }

    private final ObjectMapper objectMapper;
    private final RecordingSessionService recordingSessionService;

    @RabbitListener(
            queues = "${rabbitmq.recording-events.queue}",
            containerFactory = "manualAckListenerContainerFactory"
    )
    public void onMessage(Message message,
                          Channel channel,
                          @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {

        Outcome outcome = process(message);

        switch (outcome) {
            case ACK -> channel.basicAck(deliveryTag, false);
            case REJECT -> channel.basicReject(deliveryTag, false);
            case REQUEUE -> channel.basicNack(deliveryTag, false, true);
        }
    }

    Outcome process(Message message) {
        String messageId = message.getMessageProperties().getMessageId();
        RecordingEventMessage payload;
        try {
            payload = objectMapper.readValue(message.getBody(), RecordingEventMessage.class);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("Invalid recording event message", exception);
        } catch (Exception exception) {
            // DB unavailable, deadlock, timeout
            log.error("Transient failure (messageId={}); Adding back to the queue", messageId, exception);
            return Outcome.REQUEUE;
        }
        if (payload == null
                || payload.eventType() == null || payload.eventType().isBlank()
                || payload.deviceId() == null || payload.deviceId().isBlank()
                || payload.callSessionId() == null || payload.callSessionId().isBlank()
                || payload.timestamp() == null) {
            log.warn("Recording event must include all the fields (eventType, deviceId, callSessionId, and timestamp)");
            return Outcome.REJECT;
        }

        switch (payload.eventType()) {
            case "StartRecording" -> {
                    try {
                        recordingSessionService.startSession(payload);
                    } catch (DataIntegrityViolationException ignored) {
                    }
                    return Outcome.ACK;
            }
            case "StopRecording" -> {
                    recordingSessionService.stopSession(payload);
                    return Outcome.ACK;
            }
            default -> throw new IllegalArgumentException("Unsupported recording event type: " + payload.eventType());
        }
    }
}
