package dev.taariqghansar.recordingmanagementservice.service;

import dev.taariqghansar.recordingmanagementservice.consumer.message.RecordingEventMessage;
import dev.taariqghansar.recordingmanagementservice.dto.RecordingSessionDto;
import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import dev.taariqghansar.recordingmanagementservice.exception.RecordingNotFoundException;
import dev.taariqghansar.recordingmanagementservice.mapper.RecordingSessionMapper;
import dev.taariqghansar.recordingmanagementservice.repository.RecordingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class RecordingSessionService {

    private final RecordingSessionRepository recordingSessionRepository;
    private final RecordingSessionMapper recordingSessionMapper;
    private final RecordingSessionFileWriter recordingSessionFileWriter;

    public RecordingSessionDto create(RecordingSessionDto recordingSessionDto) {
        var entity = recordingSessionMapper.toEntity(recordingSessionDto);
        entity.setStartTime(OffsetDateTime.now());
        return recordingSessionMapper.toDto(recordingSessionRepository.save(entity));
    }

    @Transactional
    public void startSession(RecordingEventMessage message) {
        if (recordingSessionRepository.existsByCallSessionId(message.callSessionId())) {
            log.warn("Ignoring duplicate recording start for call session ID {}", message.callSessionId());
            return;
        }

        var entity = RecordingSession.builder()
                .isSessionActive(true)
                .eventType(message.eventType())
                .callSessionId(message.callSessionId())
                .deviceId(message.deviceId())
                .startTime(message.timestamp())
                .build();
        recordingSessionRepository.saveAndFlush(entity);
        recordingSessionFileWriter.startWriting(message.deviceId(), message.timestamp());
    }

    @Transactional
    public void stopSession(RecordingEventMessage message) {
        var activeSession = recordingSessionRepository.findByCallSessionId(message.callSessionId());
        if (activeSession.isEmpty()) {
            log.warn("Ignoring stop event for device {} because call session does not exist", message.deviceId());
            return;
        }
        var entity = activeSession.get();
        if (entity.getIsSessionActive() == false) {
            log.warn("Ignoring stop event for device {} because call session is inactive", message.deviceId());
            return;
        }
        entity.setEventType("StopRecording");
        entity.setIsSessionActive(false);
        entity.setEndTime(message.timestamp());
        recordingSessionFileWriter.stopWriting(message.deviceId());
    }

    public List<RecordingSessionDto> getAll() {
        return recordingSessionRepository.findAll()
                .stream()
                .map(recordingSessionMapper::toDto)
                .toList();
    }

    public RecordingSessionDto getById(Long id) {
        return recordingSessionMapper.toDto(findById(id));
    }

    public List<Path> getRecordingFilesByDeviceIdAndPeriod(
            String deviceId, OffsetDateTime startTime, OffsetDateTime endTime) {
        return recordingSessionFileWriter.findRecordingFiles(deviceId, startTime, endTime);
    }

    public RecordingSessionDto update(Long id, RecordingSessionDto dto) {
        var entity = findById(id);
        recordingSessionMapper.updateEntityFromDto(dto, entity);
        return recordingSessionMapper.toDto(recordingSessionRepository.save(entity));
    }

    public void delete(Long id) {
        recordingSessionRepository.delete(findById(id));
    }

    private RecordingSession findById(Long id) {
        return recordingSessionRepository.findById(id)
                .orElseThrow(() -> new RecordingNotFoundException(
                        "Recording session not found with id: " + id
                ));
    }

}
