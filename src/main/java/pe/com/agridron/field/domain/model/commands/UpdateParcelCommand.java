package pe.com.agridron.field.domain.model.commands;

import pe.com.agridron.field.domain.model.valueobjects.FieldGeometry;
import pe.com.agridron.field.domain.model.valueobjects.PhenologicalStage;

/**
 * Command that updates the editable information of a parcel.
 *
 * <p>Optionally updates the parcel boundary when {@code geometry} is provided.</p>
 *
 * @param parcelId          identifier of the parcel
 * @param name              new parcel name, unique inside its farm
 * @param cropId            optional crop from the read-only catalog
 * @param phenologicalStage required when {@code cropId} is present
 * @param image             new optional URL of the parcel image
 * @param geometry          optional new boundary geometry
 */
public record UpdateParcelCommand(
        Long parcelId,
        String name,
        Long cropId,
        PhenologicalStage phenologicalStage,
        String image,
        FieldGeometry geometry) {

    public UpdateParcelCommand(Long parcelId, String name, Long cropId, PhenologicalStage phenologicalStage, String image) {
        this(parcelId, name, cropId, phenologicalStage, image, null);
    }
}
