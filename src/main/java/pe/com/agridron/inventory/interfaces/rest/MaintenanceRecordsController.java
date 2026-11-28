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
import pe.com.agridron.inventory.application.commandservices.MaintenanceRecordCommandService;
import pe.com.agridron.inventory.application.queryservices.MaintenanceRecordQueryService;
import pe.com.agridron.inventory.domain.model.queries.GetAllMaintenanceRecordsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetMaintenanceRecordByIdQuery;
import pe.com.agridron.inventory.interfaces.rest.resources.CreateMaintenanceRecordResource;
import pe.com.agridron.inventory.interfaces.rest.resources.MaintenanceRecordResource;
import pe.com.agridron.inventory.interfaces.rest.transform.CreateMaintenanceRecordCommandFromResourceAssembler;
import pe.com.agridron.inventory.interfaces.rest.transform.MaintenanceRecordResourceFromEntityAssembler;
import pe.com.agridron.shared.interfaces.rest.transform.ResponseEntityAssembler;

import java.util.List;

/**
 * REST endpoints of the technical history of the drones (DR-005, TU-023).
 *
 * <p>It only allows querying and registering: the history is not updated or deleted.</p>
 */
@RestController
@RequestMapping("/api/v1/maintenance-records")
@Tag(name = "Maintenance records", description = "Technical history of the drones")
public class MaintenanceRecordsController {

    private final MaintenanceRecordCommandService maintenanceRecordCommandService;
    private final MaintenanceRecordQueryService maintenanceRecordQueryService;

    public MaintenanceRecordsController(MaintenanceRecordCommandService maintenanceRecordCommandService,
                                        MaintenanceRecordQueryService maintenanceRecordQueryService) {
        this.maintenanceRecordCommandService = maintenanceRecordCommandService;
        this.maintenanceRecordQueryService = maintenanceRecordQueryService;
    }

    @GetMapping
    @Operation(summary = "List maintenance records", description = "Retrieves every maintenance record ordered by id.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Maintenance records retrieved",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = MaintenanceRecordResource.class))))
    })
    public ResponseEntity<List<MaintenanceRecordResource>> getAllMaintenanceRecords() {
        var maintenanceRecords = maintenanceRecordQueryService.handle(new GetAllMaintenanceRecordsQuery()).stream()
                .map(MaintenanceRecordResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(maintenanceRecords);
    }

    @GetMapping("/{maintenanceRecordId}")
    @Operation(
            summary = "Get a maintenance record by ID",
            description = "Retrieves a maintenance record by its identifier.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Maintenance record found",
                    content = @Content(schema = @Schema(implementation = MaintenanceRecordResource.class))),
            @ApiResponse(responseCode = "404", description = "Maintenance record not found")
    })
    public ResponseEntity<?> getMaintenanceRecordById(
            @PathVariable
            @Parameter(description = "Maintenance record identifier", example = "1", required = true)
            Long maintenanceRecordId) {
        var result = maintenanceRecordQueryService.handle(new GetMaintenanceRecordByIdQuery(maintenanceRecordId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MaintenanceRecordResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @PostMapping
    @Operation(
            summary = "Register a maintenance",
            description = "Adds a maintenance to the history. A preventive maintenance also updates the "
                    + "service dates of the drone and resets its flight hours to 0 (DR-005).")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Maintenance record created",
                    content = @Content(schema = @Schema(implementation = MaintenanceRecordResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing data, invalid data or a future date"),
            @ApiResponse(responseCode = "404", description = "Drone not found")
    })
    public ResponseEntity<?> createMaintenanceRecord(@Valid @RequestBody CreateMaintenanceRecordResource resource) {
        var command = CreateMaintenanceRecordCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = maintenanceRecordCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MaintenanceRecordResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }
}
