package dev.taariqghansar.rmqmessagegenerator.controller;

import dev.taariqghansar.rmqmessagegenerator.dto.RecordingDto;
import dev.taariqghansar.rmqmessagegenerator.service.RecordingEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recordings")
@RequiredArgsConstructor
@Tag(name = "Recording Events", description = "Starts and stops device call recordings")
public class RecordingEventController {

    private final RecordingEventService recordingEventService;

    @Operation(
            summary = "Start recording",
            description = "Publishes a StartRecording event for a device and call session"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recording start event published",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(responseCode = "400", description = "Invalid device or call session identifier"),
            @ApiResponse(responseCode = "500", description = "Unable to publish the recording event")
    })
    @PostMapping("/start/{deviceId}/session/{callSessionId}")
    public RecordingDto startRecordingEvent(
            @Parameter(description = "Identifier of the device", required = true, example = "device-123")
            @PathVariable String deviceId,
            @Parameter(description = "Identifier of the call session", required = true, example = "session-456")
            @PathVariable String callSessionId) {
        return recordingEventService.startRecordingEvent(deviceId, callSessionId);
    }

    @Operation(
            summary = "Stop recording",
            description = "Publishes a StopRecording event for a device and call session"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recording stop event published",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(responseCode = "400", description = "Invalid device or call session identifier"),
            @ApiResponse(responseCode = "500", description = "Unable to publish the recording event")
    })
    @PostMapping("/stop/{deviceId}/session/{callSessionId}")
    public RecordingDto stopRecordingEvent(
            @Parameter(description = "Identifier of the device", required = true, example = "device-123")
            @PathVariable String deviceId,
            @Parameter(description = "Identifier of the call session", required = true, example = "session-456")
            @PathVariable String callSessionId) {
        return recordingEventService.stopRecordingEvent(deviceId, callSessionId);
    }
}
