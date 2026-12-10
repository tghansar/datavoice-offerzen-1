package dev.taariqghansar.recordingmanagementservice.controller;

import dev.taariqghansar.recordingmanagementservice.dto.RecordingSessionDto;
import dev.taariqghansar.recordingmanagementservice.service.RecordingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/recording-sessions")
@Tag(name = "Recording Sessions", description = "Manage recording sessions")
public class RecordingSessionAdminController {

    private final RecordingSessionService recordingSessionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recording session created",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public RecordingSessionDto create(@RequestBody RecordingSessionDto recordingSessionDto) {
        return recordingSessionService.create(recordingSessionDto);
    }

    @GetMapping
    @Operation(summary = "Get all recording sessions")
    @ApiResponse(responseCode = "200", description = "Recording sessions",
            content = @Content(array = @ArraySchema(
                    schema = @Schema(implementation = RecordingSessionDto.class))))
    public List<RecordingSessionDto> getAll() {
        return recordingSessionService.getAll();
    }

    @GetMapping("/{deviceId}")
    @Operation(summary = "Get a recording session by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording session found",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public RecordingSessionDto getById(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long deviceId) {
        return recordingSessionService.getById(deviceId);
    }

    @PutMapping("/{deviceId}")
    @Operation(summary = "Update a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording session updated",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public RecordingSessionDto update(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long deviceId,
            @RequestBody RecordingSessionDto recordingSessionDto) {
        return recordingSessionService.update(deviceId, recordingSessionDto);
    }

    @DeleteMapping("/{deviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recording session deleted"),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public void delete(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long deviceId) {
        recordingSessionService.delete(deviceId);
    }
}
