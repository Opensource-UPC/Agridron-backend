package pe.com.agridron.flight.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.com.agridron.flight.application.commandservices.MissionCommandService;
import pe.com.agridron.flight.application.queryservices.MissionQueryService;
import pe.com.agridron.flight.domain.model.commands.CancelMissionCommand;
import pe.com.agridron.flight.domain.model.commands.CompleteMissionCommand;
import pe.com.agridron.flight.domain.model.commands.ReportMissionIncidentCommand;
import pe.com.agridron.flight.domain.model.commands.StartMissionCommand;
import pe.com.agridron.flight.domain.model.queries.GetMissionByIdQuery;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;
import pe.com.agridron.flight.interfaces.rest.resources.CompleteMissionResource;
import pe.com.agridron.flight.interfaces.rest.resources.CreateMissionResource;
import pe.com.agridron.flight.interfaces.rest.resources.MissionResource;
import pe.com.agridron.flight.interfaces.rest.resources.ReportMissionIncidentResource;
import pe.com.agridron.flight.interfaces.rest.transform.CreateMissionCommandFromResourceAssembler;
import pe.com.agridron.flight.interfaces.rest.transform.MissionResourceFromEntityAssembler;
import pe.com.agridron.shared.interfaces.rest.transform.ResponseEntityAssembler;

import java.time.Instant;
import java.util.List;

/**
 * REST controller that exposes flight mission management endpoints (V300–V399).
 */
@RestController
@RequestMapping("/api/v1/missions")
@Tag(name = "Missions", description = "Flight mission management endpoints")
public class MissionsController {

    private final MissionCommandService missionCommandService;
    private final MissionQueryService missionQueryService;

    public MissionsController(
            MissionCommandService missionCommandService,
            MissionQueryService missionQueryService) {
        this.missionCommandService = missionCommandService;
        this.missionQueryService = missionQueryService;
    }

    // -------------------------------------------------------------------------
    // V301 – Schedule a mission
    // -------------------------------------------------------------------------

    @PostMapping
    @Operation(
            summary = "Schedule a mission (V301)",
            description = "Creates a new flight mission in SCHEDULED status.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Mission scheduled",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Parcel or drone already has an active mission")
    })
    public ResponseEntity<?> scheduleMission(@Valid @RequestBody CreateMissionResource resource) {
        var command = CreateMissionCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = missionCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    // -------------------------------------------------------------------------
    // V302 – List missions
    // -------------------------------------------------------------------------

    @GetMapping
    @Operation(
            summary = "List missions (V302)",
            description = "Returns missions matching the given filters. All filters are optional and combined with AND.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Missions retrieved",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid filter parameters")
    })
    public ResponseEntity<List<MissionResource>> listMissions(
            @RequestParam(required = false)
            @Parameter(description = "Filter by parcel id", example = "1")
            Long parcelId,

            @RequestParam(required = false)
            @Parameter(description = "Filter by drone id", example = "1")
            Long droneId,

            @RequestParam(required = false)
            @Parameter(description = "Filter by status", example = "SCHEDULED")
            MissionStatus status,

            @RequestParam(required = false)
            @Parameter(description = "Inclusive lower bound on scheduledAt (ISO 8601 UTC)",
                    example = "2026-12-01T00:00:00Z")
            Instant fromDate,

            @RequestParam(required = false)
            @Parameter(description = "Inclusive upper bound on scheduledAt (ISO 8601 UTC)",
                    example = "2026-12-31T23:59:59Z")
            Instant toDate,

            @RequestParam(required = false)
            @Parameter(description = "Zero-based page index", example = "0")
            Integer page,

            @RequestParam(required = false)
            @Parameter(description = "Page size", example = "20")
            Integer size) {

        var criteria = new MissionSearchCriteria(parcelId, droneId, status, fromDate, toDate, page, size);
        var missions = missionQueryService.handle(criteria).stream()
                .map(MissionResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(missions);
    }

    // -------------------------------------------------------------------------
    // V303 – Get mission by ID
    // -------------------------------------------------------------------------

    @GetMapping("/{missionId}")
    @Operation(
            summary = "Get a mission by ID (V303)",
            description = "Retrieves a single mission with its full lifecycle details.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Mission found",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "404", description = "Mission not found")
    })
    public ResponseEntity<?> getMissionById(
            @PathVariable
            @Parameter(description = "Mission identifier", example = "1", required = true)
            Long missionId) {
        var result = missionQueryService.handle(new GetMissionByIdQuery(missionId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    // -------------------------------------------------------------------------
    // V310 – Start a mission
    // -------------------------------------------------------------------------

    @PatchMapping("/{missionId}/start")
    @Operation(
            summary = "Start a mission (V310)",
            description = "Transitions the mission from SCHEDULED to IN_PROGRESS.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Mission started",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "404", description = "Mission not found"),
            @ApiResponse(responseCode = "409", description = "Mission is not in SCHEDULED status")
    })
    public ResponseEntity<?> startMission(
            @PathVariable
            @Parameter(description = "Mission identifier", example = "1", required = true)
            Long missionId) {
        var result = missionCommandService.handle(new StartMissionCommand(missionId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    // -------------------------------------------------------------------------
    // V320 – Complete a mission
    // -------------------------------------------------------------------------

    @PatchMapping("/{missionId}/complete")
    @Operation(
            summary = "Complete a mission (V320)",
            description = "Transitions an IN_PROGRESS mission to COMPLETED and records the sprayed area.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Mission completed",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid completion data"),
            @ApiResponse(responseCode = "404", description = "Mission not found"),
            @ApiResponse(responseCode = "409", description = "Mission is not IN_PROGRESS")
    })
    public ResponseEntity<?> completeMission(
            @PathVariable
            @Parameter(description = "Mission identifier", example = "1", required = true)
            Long missionId,
            @Valid @RequestBody CompleteMissionResource resource) {
        var result = missionCommandService.handle(
                new CompleteMissionCommand(missionId, resource.areaSprayedHectares()));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    // -------------------------------------------------------------------------
    // V330 – Cancel a mission
    // -------------------------------------------------------------------------

    @PatchMapping("/{missionId}/cancel")
    @Operation(
            summary = "Cancel a mission (V330)",
            description = "Cancels a SCHEDULED or IN_PROGRESS mission.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Mission cancelled",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "404", description = "Mission not found"),
            @ApiResponse(responseCode = "409", description = "Mission is already COMPLETED or CANCELLED")
    })
    public ResponseEntity<?> cancelMission(
            @PathVariable
            @Parameter(description = "Mission identifier", example = "1", required = true)
            Long missionId) {
        var result = missionCommandService.handle(new CancelMissionCommand(missionId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    // -------------------------------------------------------------------------
    // V340 – Report an incident
    // -------------------------------------------------------------------------

    @PostMapping("/{missionId}/incidents")
    @Operation(
            summary = "Report a mission incident (V340)",
            description = "Attaches an incident description to an IN_PROGRESS mission.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incident recorded",
                    content = @Content(schema = @Schema(implementation = MissionResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing incident description"),
            @ApiResponse(responseCode = "404", description = "Mission not found"),
            @ApiResponse(responseCode = "409", description = "Mission is not IN_PROGRESS")
    })
    public ResponseEntity<?> reportIncident(
            @PathVariable
            @Parameter(description = "Mission identifier", example = "1", required = true)
            Long missionId,
            @Valid @RequestBody ReportMissionIncidentResource resource) {
        var result = missionCommandService.handle(
                new ReportMissionIncidentCommand(missionId, resource.description()));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MissionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}
