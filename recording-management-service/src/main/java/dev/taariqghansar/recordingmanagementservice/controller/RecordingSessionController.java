package dev.taariqghansar.recordingmanagementservice.controller;

import dev.taariqghansar.recordingmanagementservice.service.RecordingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/recording-sessions")
@Tag(name = "Recording Sessions (Analyst Access)", description = "Manage recording sessions")
public class RecordingSessionController {

    private final RecordingSessionService recordingSessionService;


    @GetMapping(value = "/device/{deviceId}", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Download the recording file for a device within a start-time range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording file download",
                    content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "400", description = "Start time must not be after end time"),
            @ApiResponse(responseCode = "404", description = "No recording file found in the requested range"),
            @ApiResponse(responseCode = "409", description = "Multiple files match; narrow the time range")
    })
    public ResponseEntity<Resource> getByDeviceIdAndPeriod(
            @Parameter(description = "Device ID", example = "device-id-8")
            @PathVariable("deviceId") String deviceId,
            @Parameter(description = "Inclusive start of the session start-time range",
                    example = "2026-11-26T00:12:00Z")
            @RequestParam OffsetDateTime startTime,
            @Parameter(description = "Inclusive end of the session start-time range",
                    example = "2026-11-27T00:12:45Z")
            @RequestParam OffsetDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startTime must be before or equal to endTime");
        }

        List<Path> files = recordingSessionService.getRecordingFilesByDeviceIdAndPeriod(deviceId, startTime, endTime);
        if (files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No recording file found in the requested range");
        }
        if (files.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Multiple recording files match; narrow the time range");
        }

        var file = files.getFirst();
        var resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(file.toFile().length())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.getFileName().toString()).build().toString())
                .body(resource);
    }
}
