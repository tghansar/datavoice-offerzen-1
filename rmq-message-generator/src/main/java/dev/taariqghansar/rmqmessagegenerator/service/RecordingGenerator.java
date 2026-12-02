package dev.taariqghansar.rmqmessagegenerator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecordingGenerator {

    private static final int MAX_DEVICE_ID = 20;

    private final Map<String, String> activeSessions = new HashMap<>();

    private final RecordingEventService recordingEventService;

    @Scheduled(fixedDelay = 5000)
    public synchronized void generateRandomEvent() {
        String deviceId = "device-id-" + ThreadLocalRandom.current().nextInt(1, MAX_DEVICE_ID + 1);
        String callSessionId = activeSessions.get(deviceId);

        if (callSessionId == null) {
            callSessionId = UUID.randomUUID().toString();
            recordingEventService.startRecordingEvent(deviceId, callSessionId);
            activeSessions.put(deviceId, callSessionId);
            log.info("start event for {}", deviceId);
            return;
        }

        recordingEventService.stopRecordingEvent(deviceId, callSessionId);
        activeSessions.remove(deviceId);
        log.info("stop event for {}", deviceId);
    }
}
