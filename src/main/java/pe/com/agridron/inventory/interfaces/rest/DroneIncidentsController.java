package pe.com.agridron.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.agridron.inventory.application.commandservices.DroneIncidentCommandService;
import pe.com.agridron.inventory.application.queryservices.DroneIncidentQueryService;
import pe.com.agridron.inventory.domain.model.queries.GetAllDroneIncidentsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetDroneIncidentByIdQuery;
import pe.com.agridron.inventory.interfaces.rest.resources.DroneIncidentResource;
import pe.com.agridron.inventory.interfaces.rest.resources.RegisterDroneRepairResource;
import pe.com.agridron.inventory.interfaces.rest.resources.ReportDroneIncidentResource;
import pe.com.agridron.inventory.interfaces.rest.transform.DroneIncidentResourceFromEntityAssembler;
import pe.com.agridron.inventory.interfaces.rest.transform.RegisterDroneRepairCommandFromResourceAssembler;
import pe.com.agridron.inventory.interfaces.rest.transform.ReportDroneIncidentCommandFromResourceAssembler;
import pe.com.agridron.shared.interfaces.rest.transform.ResponseEntityAssembler;

import java.util.List;

/**
 * REST endpoints of the drone failures and their repair (DR-006, TU-027).
 *
 * <p>Incidents are history: they are not updated or deleted, only repaired.</p>
 */
@RestController
@RequestMapping("/api/v1/drone-incidents")
@Tag(name = "Drone incidents", description = "Drone failures and their repair")
public class DroneIncidentsController {

    private final DroneIncidentCommandService droneIncidentCommandService;
    private final DroneIncidentQueryService droneIncidentQueryService;

    public DroneIncidentsController(DroneIncidentCommandService droneIncidentCommandService,
                                    DroneIncidentQueryService droneIncidentQueryService) {
        this.droneIncidentCommandService = droneIncidentCommandService;
        this.droneIncidentQueryService = droneIncidentQueryService;
    }

    @GetMapping
    @Operation(summary = "List drone incidents", description = "Retrieves every drone incident ordered by id.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Drone incidents retrieved",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = DroneIncidentResource.class))))
    })
    public ResponseEntity<List<DroneIncidentResource>> getAllDroneIncidents() {
        var droneIncidents = droneIncidentQueryService.handle(new GetAllDroneIncidentsQuery()).stream()
                .map(DroneIncidentResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(droneIncidents);
    }

    @GetMapping("/{droneIncidentId}")
    @Operation(summary = "Get a drone incident by ID", description = "Retrieves a drone incident by its identifier.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Drone incident found",
                    content = @Content(schema = @Schema(implementation = DroneIncidentResource.class))),
            @ApiResponse(responseCode = "404", description = "Drone incident not found")
    })
    public ResponseEntity<?> getDroneIncidentById(
            @PathVariable
            @Parameter(description = "Drone incident identifier", example = "1", required = true)
            Long droneIncidentId) {
        var result = droneIncidentQueryService.handle(new GetDroneIncidentByIdQuery(droneIncidentId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                DroneIncidentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @PostMapping
    @Operation(
            summary = "Report a drone failure",
            description = "Creates an incident pending repair and sets the drone out of service (DR-006).")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Drone incident created",
                    content = @Content(schema = @Schema(implementation = DroneIncidentResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing or invalid data"),
            @ApiResponse(responseCode = "404", description = "Drone not found"),
            @ApiResponse(responseCode = "409", description = "The drone already has an incident pending repair"),
            @ApiResponse(responseCode = "422", description = "The drone is already out of service")
    })
    public ResponseEntity<?> reportDroneIncident(@Valid @RequestBody ReportDroneIncidentResource resource) {
        var command = ReportDroneIncidentCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = droneIncidentCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                DroneIncidentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @PostMapping("/{droneIncidentId}/repair")
    @Operation(
            summary = "Register the repair of an incident",
            description = "Creates a corrective maintenance, resolves the incident and sets the drone "
                    + "available again, in one transaction (DR-006).")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incident resolved",
                    content = @Content(schema = @Schema(implementation = DroneIncidentResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing data, invalid data or a wrong date"),
            @ApiResponse(responseCode = "404", description = "Drone incident not found"),
            @ApiResponse(responseCode = "422", description = "The incident is already resolved")
    })
    public ResponseEntity<?> registerDroneRepair(
            @PathVariable
            @Parameter(description = "Drone incident identifier", example = "1", required = true)
            Long droneIncidentId,
            @Valid @RequestBody RegisterDroneRepairResource resource) {
        var command = RegisterDroneRepairCommandFromResourceAssembler.toCommandFromResource(
                droneIncidentId,
                resource);
        var result = droneIncidentCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                DroneIncidentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}
