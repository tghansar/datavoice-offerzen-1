package dev.taariqghansar.recordingmanagementservice.consumer.message;

import java.time.OffsetDateTime;

public record RecordingEventMessage(
        String eventType,
        String callSessionId,
        String deviceId,
        OffsetDateTime timestamp
) {}
