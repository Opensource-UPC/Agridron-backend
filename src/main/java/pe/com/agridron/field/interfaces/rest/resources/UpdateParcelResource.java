package pe.com.agridron.field.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pe.com.agridron.field.domain.model.valueobjects.PhenologicalStage;

/**
 * Request body for updating the editable data of a parcel.
 *
 * <p>The boundary is optionally changed by providing {@code geometry}, or through the
 * dedicated geometry endpoint.</p>
 *
 * @param name              new parcel name, unique inside its farm
 * @param cropId            optional crop from the read-only catalog
 * @param phenologicalStage required when {@code cropId} is present
 * @param image             new optional URL of the parcel image
 * @param geometry          optional new boundary polygon as GeoJSON
 */
@Schema(name = "UpdateParcelRequest", description = "Data required to update a parcel")
public record UpdateParcelResource(
        @Schema(description = "Parcel name", example = "Lote 1")
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String name,

        @Schema(description = "Optional crop identifier", example = "2")
        @Positive(message = "must be a positive number")
        Long cropId,

        @Schema(description = "Phenological stage; required when cropId is present", example = "FLOWERING")
        PhenologicalStage phenologicalStage,

        @Schema(description = "Parcel image URL", example = "https://example.com/parcel.jpg", nullable = true)
        @Size(max = 500, message = "must have at most 500 characters")
        String image,

        @Schema(description = "Optional new boundary polygon as GeoJSON", nullable = true)
        @Valid
        PolygonResource geometry) {

    public UpdateParcelResource(String name, Long cropId, PhenologicalStage phenologicalStage, String image) {
        this(name, cropId, phenologicalStage, image, null);
    }
}
