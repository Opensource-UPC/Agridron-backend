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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.agridron.inventory.application.commandservices.AgrochemicalCommandService;
import pe.com.agridron.inventory.application.queryservices.AgrochemicalQueryService;
import pe.com.agridron.inventory.domain.model.commands.DeleteAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.queries.GetAgrochemicalByIdQuery;
import pe.com.agridron.inventory.domain.model.queries.GetAllAgrochemicalsQuery;
import pe.com.agridron.inventory.interfaces.rest.resources.AgrochemicalResource;
import pe.com.agridron.inventory.interfaces.rest.resources.CreateAgrochemicalResource;
import pe.com.agridron.inventory.interfaces.rest.resources.UpdateAgrochemicalResource;
import pe.com.agridron.inventory.interfaces.rest.transform.AgrochemicalResourceFromEntityAssembler;
import pe.com.agridron.inventory.interfaces.rest.transform.CreateAgrochemicalCommandFromResourceAssembler;
import pe.com.agridron.inventory.interfaces.rest.transform.UpdateAgrochemicalCommandFromResourceAssembler;
import pe.com.agridron.shared.interfaces.rest.transform.ResponseEntityAssembler;

import java.util.List;

/**
 * REST endpoints of the agrochemical products (DR-003, TU-022).
 */
@RestController
@RequestMapping("/api/v1/agrochemicals")
@Tag(name = "Agrochemicals", description = "Agrochemical products and their stock")
public class AgrochemicalsController {

    private final AgrochemicalCommandService agrochemicalCommandService;
    private final AgrochemicalQueryService agrochemicalQueryService;

    public AgrochemicalsController(AgrochemicalCommandService agrochemicalCommandService,
                                   AgrochemicalQueryService agrochemicalQueryService) {
        this.agrochemicalCommandService = agrochemicalCommandService;
        this.agrochemicalQueryService = agrochemicalQueryService;
    }

    @GetMapping
    @Operation(
            summary = "List agrochemicals",
            description = "Retrieves every agrochemical ordered by id, with its low stock and expired warnings.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Agrochemicals retrieved",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = AgrochemicalResource.class))))
    })
    public ResponseEntity<List<AgrochemicalResource>> getAllAgrochemicals() {
        var agrochemicals = agrochemicalQueryService.handle(new GetAllAgrochemicalsQuery()).stream()
                .map(AgrochemicalResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(agrochemicals);
    }

    @GetMapping("/{agrochemicalId}")
    @Operation(summary = "Get an agrochemical by ID", description = "Retrieves an agrochemical by its identifier.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Agrochemical found",
                    content = @Content(schema = @Schema(implementation = AgrochemicalResource.class))),
            @ApiResponse(responseCode = "404", description = "Agrochemical not found")
    })
    public ResponseEntity<?> getAgrochemicalById(
            @PathVariable
            @Parameter(description = "Agrochemical identifier", example = "1", required = true)
            Long agrochemicalId) {
        var result = agrochemicalQueryService.handle(new GetAgrochemicalByIdQuery(agrochemicalId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                AgrochemicalResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @PostMapping
    @Operation(
            summary = "Register an agrochemical",
            description = "Registers an agrochemical. The expiration date must not be in the past.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Agrochemical created",
                    content = @Content(schema = @Schema(implementation = AgrochemicalResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing or invalid data")
    })
    public ResponseEntity<?> createAgrochemical(@Valid @RequestBody CreateAgrochemicalResource resource) {
        var command = CreateAgrochemicalCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = agrochemicalCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                AgrochemicalResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @PutMapping("/{agrochemicalId}")
    @Operation(summary = "Update an agrochemical", description = "Replaces the data of an agrochemical.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Agrochemical updated",
                    content = @Content(schema = @Schema(implementation = AgrochemicalResource.class))),
            @ApiResponse(responseCode = "400", description = "Missing or invalid data"),
            @ApiResponse(responseCode = "404", description = "Agrochemical not found")
    })
    public ResponseEntity<?> updateAgrochemical(
            @PathVariable
            @Parameter(description = "Agrochemical identifier", example = "1", required = true)
            Long agrochemicalId,
            @Valid @RequestBody UpdateAgrochemicalResource resource) {
        var command = UpdateAgrochemicalCommandFromResourceAssembler.toCommandFromResource(
                agrochemicalId,
                resource);
        var result = agrochemicalCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                AgrochemicalResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @DeleteMapping("/{agrochemicalId}")
    @Operation(summary = "Delete an agrochemical", description = "Removes an agrochemical.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Agrochemical deleted"),
            @ApiResponse(responseCode = "404", description = "Agrochemical not found")
    })
    public ResponseEntity<?> deleteAgrochemical(
            @PathVariable
            @Parameter(description = "Agrochemical identifier", example = "1", required = true)
            Long agrochemicalId) {
        var result = agrochemicalCommandService.handle(new DeleteAgrochemicalCommand(agrochemicalId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                deletedId -> null,
                HttpStatus.NO_CONTENT);
    }
}
