package dev.taariqghansar.rmqmessagegenerator.service;

import dev.taariqghansar.rmqmessagegenerator.dto.RecordingDto;
import dev.taariqghansar.rmqmessagegenerator.producer.RecordingEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class RecordingEventService {

    private final RecordingEventProducer recordingEventProducer;

    public RecordingDto startRecordingEvent(String deviceId, String callSessionId) {
        return publishEvent(deviceId, "StartRecording", callSessionId);
    }

    public RecordingDto stopRecordingEvent(String deviceId, String callSessionId) {
        return publishEvent(deviceId, "StopRecording", callSessionId);
    }

    private RecordingDto publishEvent(String deviceId, String eventType, String callSessionId) {
        var event = RecordingDto.builder()
                .eventType(eventType)
                .callSessionId(callSessionId)
                .deviceId(deviceId)
                .timestamp(OffsetDateTime.now())
                .build();
        recordingEventProducer.send(event);
        return event;
    }
}
